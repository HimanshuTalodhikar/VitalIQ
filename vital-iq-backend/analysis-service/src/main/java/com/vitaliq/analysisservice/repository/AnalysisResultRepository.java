package com.vitaliq.analysisservice.repository;

import com.vitaliq.analysisservice.entity.BloodAnalysisResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnalysisResultRepository extends JpaRepository<BloodAnalysisResult, Long> {
    List<BloodAnalysisResult> findByUserId(String userId);
    BloodAnalysisResult findByReportId(String reportId);
}
