package com.poc.blackbox.repository;

import com.poc.blackbox.model.CrashRecord;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CrashRecordRepository extends MongoRepository<CrashRecord, String> {
    List<CrashRecord> findTop20ByOrderByCrashTimestampDesc();
}
