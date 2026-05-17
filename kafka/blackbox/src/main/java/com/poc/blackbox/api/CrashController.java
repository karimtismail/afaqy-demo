package com.poc.blackbox.api;

import com.poc.blackbox.model.CrashRecord;
import com.poc.blackbox.repository.CrashRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/incidents")
@RequiredArgsConstructor
public class CrashController {

    private final CrashRecordRepository repo;

    @GetMapping
    public List<CrashRecord> recent() {
        return repo.findTop20ByOrderByCrashTimestampDesc();
    }

    @GetMapping("/{id}")
    public ResponseEntity<CrashRecord> get(@PathVariable String id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
