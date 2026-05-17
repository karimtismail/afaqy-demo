package com.poc.blackbox.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Telemetry {
    private String vehicleId;
    private long timestamp;
    private double lat;
    private double lon;
    private double speedKmh;
    private double headingDeg;
    private double accelG;
    private double fuelPct;
    private boolean ignitionOn;
    private boolean crashFlag;
}
