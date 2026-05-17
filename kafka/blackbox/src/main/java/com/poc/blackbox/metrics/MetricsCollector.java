package com.poc.blackbox.metrics;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.locks.ReentrantLock;

/**
 * In-memory counters for the dashboard metrics bar.
 *
 * messagesPerSec — rolling rate over a 5-second sliding window.
 * crashesSealed  — monotonic count since process start.
 * avgLatencyMs   — rolling average over the last 100 latency samples.
 */
@Component
public class MetricsCollector {

    private static final int WINDOW_SECONDS = 5;
    private static final int LATENCY_SAMPLES = 100;

    private final long[] perSecondCounts = new long[WINDOW_SECONDS];
    private final long[] perSecondSlot   = new long[WINDOW_SECONDS]; // which epoch-second is in this slot
    private final ReentrantLock windowLock = new ReentrantLock();

    private final LongAdder crashesSealed = new LongAdder();

    private final long[] latencySamples = new long[LATENCY_SAMPLES];
    private final AtomicLong latencyIndex = new AtomicLong(0);
    private final AtomicLong latencyFilled = new AtomicLong(0);

    /** Call once per telemetry message arrived at the recorder. */
    public void recordMessage(long producedAtMs) {
        long now = System.currentTimeMillis();
        long latency = Math.max(0, now - producedAtMs);

        // Latency: ring buffer of last N samples
        long idx = latencyIndex.getAndIncrement() % LATENCY_SAMPLES;
        latencySamples[(int) idx] = latency;
        if (latencyFilled.get() < LATENCY_SAMPLES) latencyFilled.incrementAndGet();

        // Throughput: bucket counts by epoch-second
        long sec = now / 1000L;
        int slot = (int) (sec % WINDOW_SECONDS);
        windowLock.lock();
        try {
            if (perSecondSlot[slot] != sec) {
                perSecondSlot[slot] = sec;
                perSecondCounts[slot] = 0;
            }
            perSecondCounts[slot]++;
        } finally {
            windowLock.unlock();
        }
    }

    public void recordCrashSealed() {
        crashesSealed.increment();
    }

    public Snapshot snapshot() {
        long now = System.currentTimeMillis() / 1000L;
        long sum = 0;
        int validBuckets = 0;
        windowLock.lock();
        try {
            for (int i = 0; i < WINDOW_SECONDS; i++) {
                // Only count buckets whose epoch-second is within the last WINDOW_SECONDS seconds
                if (now - perSecondSlot[i] < WINDOW_SECONDS) {
                    sum += perSecondCounts[i];
                    validBuckets++;
                }
            }
        } finally {
            windowLock.unlock();
        }
        double rate = validBuckets == 0 ? 0.0 : (double) sum / Math.max(1, validBuckets);

        long filled = Math.min(latencyFilled.get(), LATENCY_SAMPLES);
        long latSum = 0;
        for (int i = 0; i < filled; i++) latSum += latencySamples[i];
        double avgLatency = filled == 0 ? 0.0 : (double) latSum / filled;

        return new Snapshot(rate, crashesSealed.sum(), avgLatency);
    }

    public record Snapshot(double messagesPerSec, long crashesSealed, double avgLatencyMs) {}
}
