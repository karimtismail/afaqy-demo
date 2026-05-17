package com.poc.blackbox.simulator;

import lombok.Data;

import java.util.concurrent.atomic.AtomicBoolean;

@Data
public class VehicleState {
    private final String vehicleId;
    private double lat;
    private double lon;
    private double speedKmh;
    private double headingDeg;
    private double fuelPct = 80.0;
    private final AtomicBoolean crashRequested = new AtomicBoolean(false);
    private final AtomicBoolean crashed = new AtomicBoolean(false);

    public VehicleState(String vehicleId, double lat, double lon, double headingDeg, double speedKmh) {
        this.vehicleId = vehicleId;
        this.lat = lat;
        this.lon = lon;
        this.headingDeg = headingDeg;
        this.speedKmh = speedKmh;
    }

    public boolean consumeCrashRequest() {
        return crashRequested.compareAndSet(true, false);
    }

    public void requestCrash() {
        crashRequested.set(true);
    }

    public boolean isCrashed() {
        return crashed.get();
    }

    public void markCrashed() {
        crashed.set(true);
        speedKmh = 0;
    }

    public void revive() {
        crashed.set(false);
        crashRequested.set(false);
        speedKmh = 30 + Math.random() * 30;
    }
}
