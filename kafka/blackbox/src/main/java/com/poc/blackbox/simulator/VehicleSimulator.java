package com.poc.blackbox.simulator;

import com.poc.blackbox.model.Telemetry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "blackbox.simulator", name = "enabled", havingValue = "true", matchIfMissing = true)
public class VehicleSimulator {

    private static final String TOPIC = "vehicle.telemetry";
    private static final double EARTH_RADIUS_KM = 6371.0;

    private final KafkaTemplate<String, Telemetry> kafka;
    private final Random rng = new Random(42);
    private final Map<String, VehicleState> vehicles = new ConcurrentHashMap<>();
    private final java.util.concurrent.ScheduledExecutorService cascadeExecutor =
            java.util.concurrent.Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "cascade-scheduler");
                t.setDaemon(true);
                return t;
            });

    @Value("${blackbox.simulator.vehicle-count:8}")
    private int vehicleCount;

    @Value("${blackbox.simulator.center-lat:30.0444}")
    private double centerLat;

    @Value("${blackbox.simulator.center-lon:31.2357}")
    private double centerLon;

    @Value("${blackbox.simulator.spread-km:5}")
    private double spreadKm;

    @Value("${blackbox.simulator.boundary-km:8}")
    private double boundaryKm;

    @PostConstruct
    public void seed() {
        for (int i = 1; i <= vehicleCount; i++) {
            String id = String.format("V-%03d", i);
            double dLat = (rng.nextDouble() - 0.5) * 2 * spreadKm / 111.0;
            double dLon = (rng.nextDouble() - 0.5) * 2 * spreadKm / (111.0 * Math.cos(Math.toRadians(centerLat)));
            double heading = rng.nextDouble() * 360;
            double speed = 30 + rng.nextDouble() * 50;
            vehicles.put(id, new VehicleState(id, centerLat + dLat, centerLon + dLon, heading, speed));
        }
        log.info("Seeded {} vehicles around ({}, {})", vehicleCount, centerLat, centerLon);
    }

    @Scheduled(fixedRateString = "${blackbox.simulator.tick-ms:1000}")
    public void tick() {
        long now = System.currentTimeMillis();
        for (VehicleState v : vehicles.values()) {
            kafka.send(TOPIC, v.getVehicleId(), nextFrame(v, now));
        }
    }

    private Telemetry nextFrame(VehicleState v, long now) {
        if (v.isCrashed()) {
            return frame(v, now, 0.0, 0.0, false);
        }

        if (v.consumeCrashRequest()) {
            v.markCrashed();
            double accelG = -8.0 - rng.nextDouble() * 4;
            log.warn("CRASH simulated for {}", v.getVehicleId());
            return frame(v, now, 0.0, accelG, true);
        }

        advance(v);
        return frame(v, now, v.getSpeedKmh(), jitter(0.0, 0.3), false);
    }

    private Telemetry frame(VehicleState v, long now, double speed, double accelG, boolean crashFlag) {
        return Telemetry.builder()
                .vehicleId(v.getVehicleId())
                .timestamp(now)
                .lat(round(v.getLat(), 6))
                .lon(round(v.getLon(), 6))
                .speedKmh(round(speed, 2))
                .headingDeg(round(v.getHeadingDeg(), 1))
                .accelG(round(accelG, 2))
                .fuelPct(round(v.getFuelPct(), 2))
                .ignitionOn(!v.isCrashed())
                .crashFlag(crashFlag)
                .build();
    }

    private void advance(VehicleState v) {
        if (haversineKm(v.getLat(), v.getLon(), centerLat, centerLon) > boundaryKm) {
            v.setHeadingDeg(bearingDeg(v.getLat(), v.getLon(), centerLat, centerLon));
        } else {
            v.setHeadingDeg((v.getHeadingDeg() + jitter(0, 8) + 360) % 360);
        }
        v.setSpeedKmh(clamp(v.getSpeedKmh() + jitter(0, 3), 0, 120));

        double distKm = v.getSpeedKmh() / 3600.0;
        double bearingRad = Math.toRadians(v.getHeadingDeg());
        double latRad = Math.toRadians(v.getLat());
        double lonRad = Math.toRadians(v.getLon());

        double newLat = Math.asin(Math.sin(latRad) * Math.cos(distKm / EARTH_RADIUS_KM)
                + Math.cos(latRad) * Math.sin(distKm / EARTH_RADIUS_KM) * Math.cos(bearingRad));
        double newLon = lonRad + Math.atan2(
                Math.sin(bearingRad) * Math.sin(distKm / EARTH_RADIUS_KM) * Math.cos(latRad),
                Math.cos(distKm / EARTH_RADIUS_KM) - Math.sin(latRad) * Math.sin(newLat));

        v.setLat(Math.toDegrees(newLat));
        v.setLon(Math.toDegrees(newLon));
        v.setFuelPct(Math.max(0, v.getFuelPct() - 0.001));
    }

    public Map<String, VehicleState> getVehicles() {
        return vehicles;
    }

    public CrashRequestResult requestCrash(String vehicleId) {
        VehicleState v = vehicles.get(vehicleId);
        if (v == null) return CrashRequestResult.NOT_FOUND;
        if (v.isCrashed()) return CrashRequestResult.ALREADY_CRASHED;
        v.requestCrash();
        return CrashRequestResult.SCHEDULED;
    }

    public boolean reviveVehicle(String vehicleId) {
        VehicleState v = vehicles.get(vehicleId);
        if (v == null || !v.isCrashed()) return false;
        v.revive();
        log.info("Vehicle {} revived for next demo run", vehicleId);
        return true;
    }

    /** Revives all crashed vehicles. Returns the count revived. */
    public int reviveAll() {
        int count = 0;
        for (VehicleState v : vehicles.values()) {
            if (v.isCrashed()) {
                v.revive();
                count++;
            }
        }
        if (count > 0) log.info("Revived {} vehicles for next demo run", count);
        return count;
    }

    /** Picks one healthy vehicle at random and crashes it. Returns the chosen id, or null if all crashed. */
    public String crashOneRandom() {
        java.util.List<VehicleState> healthy = vehicles.values().stream()
                .filter(v -> !v.isCrashed())
                .collect(java.util.stream.Collectors.toList());
        if (healthy.isEmpty()) return null;
        VehicleState chosen = healthy.get(rng.nextInt(healthy.size()));
        chosen.requestCrash();
        log.info("Demo scenario 'single' → scheduled crash for {}", chosen.getVehicleId());
        return chosen.getVehicleId();
    }

    /** Schedules 3 crashes spaced 5 seconds apart, picking healthy vehicles each time. */
    public java.util.List<String> scheduleCascade() {
        java.util.List<String> scheduled = new java.util.ArrayList<>();
        // Fire the first crash immediately, then 5s and 10s later.
        for (int i = 0; i < 3; i++) {
            int delaySec = i * 5;
            cascadeExecutor.schedule(() -> {
                String id = crashOneRandom();
                if (id != null) log.info("Cascade tick → crashed {}", id);
                else log.info("Cascade tick → no healthy vehicles left");
            }, delaySec, java.util.concurrent.TimeUnit.SECONDS);
        }
        scheduled.add("scheduled 3 crashes over 10 seconds");
        return scheduled;
    }

    public enum CrashRequestResult { SCHEDULED, NOT_FOUND, ALREADY_CRASHED }

    private double jitter(double mean, double spread) {
        return mean + (rng.nextDouble() - 0.5) * 2 * spread;
    }

    private double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private double round(double v, int decimals) {
        double scale = Math.pow(10, decimals);
        return Math.round(v * scale) / scale;
    }

    private static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                  * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * EARTH_RADIUS_KM * Math.asin(Math.sqrt(a));
    }

    private static double bearingDeg(double lat1, double lon1, double lat2, double lon2) {
        double phi1 = Math.toRadians(lat1);
        double phi2 = Math.toRadians(lat2);
        double dLambda = Math.toRadians(lon2 - lon1);
        double y = Math.sin(dLambda) * Math.cos(phi2);
        double x = Math.cos(phi1) * Math.sin(phi2)
                 - Math.sin(phi1) * Math.cos(phi2) * Math.cos(dLambda);
        return (Math.toDegrees(Math.atan2(y, x)) + 360) % 360;
    }
}
