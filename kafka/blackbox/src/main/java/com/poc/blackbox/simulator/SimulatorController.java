package com.poc.blackbox.simulator;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sim")
@RequiredArgsConstructor
public class SimulatorController {

    private final VehicleSimulator simulator;

    @GetMapping("/vehicles")
    public Map<String, Object> list() {
        return simulator.getVehicles().values().stream()
                .collect(Collectors.toMap(
                        VehicleState::getVehicleId,
                        v -> Map.of(
                                "lat", v.getLat(),
                                "lon", v.getLon(),
                                "speedKmh", v.getSpeedKmh(),
                                "headingDeg", v.getHeadingDeg(),
                                "fuelPct", v.getFuelPct(),
                                "crashed", v.isCrashed()
                        )));
    }

    @PostMapping("/crash/{vehicleId}")
    public ResponseEntity<Map<String, Object>> crash(@PathVariable String vehicleId) {
        return switch (simulator.requestCrash(vehicleId)) {
            case SCHEDULED -> ResponseEntity.ok(Map.of("scheduled", true, "vehicleId", vehicleId));
            case NOT_FOUND -> ResponseEntity.notFound().build();
            case ALREADY_CRASHED -> ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "vehicle already crashed", "vehicleId", vehicleId));
        };
    }

    @PostMapping("/reset/{vehicleId}")
    public ResponseEntity<Map<String, Object>> reset(@PathVariable String vehicleId) {
        boolean revived = simulator.reviveVehicle(vehicleId);
        if (!revived) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "vehicle not found or not crashed", "vehicleId", vehicleId));
        }
        return ResponseEntity.ok(Map.of("revived", true, "vehicleId", vehicleId));
    }

    @PostMapping("/reset-all")
    public ResponseEntity<Map<String, Object>> resetAll() {
        int count = simulator.reviveAll();
        return ResponseEntity.ok(Map.of("revived", count));
    }

    @PostMapping("/scenario/single")
    public ResponseEntity<Map<String, Object>> scenarioSingle() {
        String id = simulator.crashOneRandom();
        if (id == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "all vehicles already crashed"));
        }
        return ResponseEntity.ok(Map.of("scenario", "single", "vehicleId", id));
    }

    @PostMapping("/scenario/cascade")
    public ResponseEntity<Map<String, Object>> scenarioCascade() {
        simulator.scheduleCascade();
        return ResponseEntity.ok(Map.of("scenario", "cascade",
                "schedule", "3 crashes spaced 5 seconds apart"));
    }
}
