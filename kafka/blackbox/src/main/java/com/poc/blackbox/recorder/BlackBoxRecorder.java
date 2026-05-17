package com.poc.blackbox.recorder;

import com.poc.blackbox.api.LiveBroadcaster;
import com.poc.blackbox.metrics.MetricsCollector;
import com.poc.blackbox.model.CrashRecord;
import com.poc.blackbox.model.Telemetry;
import com.poc.blackbox.repository.CrashRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class BlackBoxRecorder {

    private static final String ALERTS_TOPIC = "vehicle.alerts";

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;
    private final CrashRecordRepository crashRepo;
    private final LiveBroadcaster broadcaster;
    private final KafkaTemplate<String, Object> kafka;
    private final MetricsCollector metrics;

    @Value("${blackbox.buffer.window-seconds:60}")
    private int windowSeconds;

    @Value("${blackbox.crash.decel-g-threshold:4.0}")
    private double decelThreshold;

    @KafkaListener(topics = "vehicle.telemetry", groupId = "blackbox-recorder")
    public void onTelemetry(Telemetry t) {
        metrics.recordMessage(t.getTimestamp());
        try {
            String key = "blackbox:" + t.getVehicleId();
            String json = mapper.writeValueAsString(t);

            ZSetOperations<String, String> z = redis.opsForZSet();
            z.add(key, json, t.getTimestamp());
            long cutoff = t.getTimestamp() - (windowSeconds * 1000L);
            z.removeRangeByScore(key, Double.NEGATIVE_INFINITY, cutoff);
            redis.expire(key, java.time.Duration.ofMinutes(10));

            redis.opsForGeo().add("vehicles:positions",
                    new org.springframework.data.geo.Point(t.getLon(), t.getLat()),
                    t.getVehicleId());

            broadcaster.broadcast(mapper.writeValueAsString(new PositionEvent(
                    "position", t.getVehicleId(), t.getLat(), t.getLon(),
                    t.getSpeedKmh(), t.getHeadingDeg(), t.getFuelPct(),
                    t.isIgnitionOn(), t.isCrashFlag())));

            if (t.isCrashFlag() || t.getAccelG() <= -decelThreshold) {
                handleCrash(t, key);
            }
        } catch (Exception e) {
            log.error("Failed to process telemetry for {}: {}", t.getVehicleId(), e.getMessage(), e);
        }
    }

    private void handleCrash(Telemetry crash, String redisKey) {
        Set<String> raw = redis.opsForZSet().range(redisKey, 0, -1);
        if (raw == null || raw.isEmpty()) {
            log.warn("Crash detected for {} but Redis buffer empty", crash.getVehicleId());
            return;
        }

        List<Telemetry> frames = new ArrayList<>(raw.size());
        double maxDecel = 0;
        for (String s : raw) {
            Telemetry f = mapper.readValue(s, Telemetry.class);
            frames.add(f);
            if (f.getAccelG() < maxDecel) maxDecel = f.getAccelG();
        }

        String hash = sha256(mapper.writeValueAsBytes(frames));

        CrashRecord rec = CrashRecord.builder()
                .id(UUID.randomUUID().toString())
                .vehicleId(crash.getVehicleId())
                .crashTimestamp(crash.getTimestamp())
                .crashLat(crash.getLat())
                .crashLon(crash.getLon())
                .maxDecelG(maxDecel)
                .frameCount(frames.size())
                .hash(hash)
                .frames(frames)
                .build();

        crashRepo.save(rec);
        metrics.recordCrashSealed();
        log.warn("BLACK BOX SEALED: vehicle={} frames={} maxDecel={}G hash={}",
                rec.getVehicleId(), rec.getFrameCount(), rec.getMaxDecelG(), hash.substring(0, 12));

        kafka.send(ALERTS_TOPIC, crash.getVehicleId(), rec);

        broadcaster.broadcast(mapper.writeValueAsString(new CrashEvent(
                "crash",
                rec.getId(),
                rec.getVehicleId(),
                rec.getCrashTimestamp(),
                rec.getCrashLat(),
                rec.getCrashLon(),
                rec.getMaxDecelG(),
                rec.getFrameCount(),
                rec.getHash(),
                frames)));
    }

    private static String sha256(byte[] bytes) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private record PositionEvent(String type, String vehicleId, double lat, double lon,
                                 double speedKmh, double headingDeg, double fuelPct,
                                 boolean ignitionOn, boolean crashFlag) {}

    private record CrashEvent(String type, String crashId, String vehicleId, long crashTimestamp,
                              double lat, double lon, double maxDecelG, int frameCount, String hash,
                              List<Telemetry> frames) {}
}
