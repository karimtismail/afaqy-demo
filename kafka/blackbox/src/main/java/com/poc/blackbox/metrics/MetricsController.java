package com.poc.blackbox.metrics;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/metrics")
@RequiredArgsConstructor
public class MetricsController {

    private final MetricsCollector collector;

    @GetMapping
    public MetricsCollector.Snapshot snapshot() {
        return collector.snapshot();
    }
}
