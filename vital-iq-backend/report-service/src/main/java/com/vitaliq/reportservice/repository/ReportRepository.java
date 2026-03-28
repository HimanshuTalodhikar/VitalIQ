package com.vitaliq.reportservice.repository;

import com.vitaliq.reportservice.entity.ReportMetadata;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRepository extends MongoRepository<ReportMetadata, String> {
    List<ReportMetadata> findByUserId(String userId);
}
