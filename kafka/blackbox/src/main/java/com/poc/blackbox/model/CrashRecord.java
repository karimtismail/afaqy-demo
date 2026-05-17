package com.poc.blackbox.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("crash_records")
public class CrashRecord {
    @Id
    private String id;
    private String vehicleId;
    private long crashTimestamp;
    private double crashLat;
    private double crashLon;
    private double maxDecelG;
    private int frameCount;
    private String hash;
    private List<Telemetry> frames;
}
