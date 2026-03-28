package com.vitaliq.analysisservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class BloodAnalysisResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String reportId;
    private String userId;

    private String overallHealthScore;
    
    // In a real system, these would be complex nested JSON structures/entities
    // Storing as simple string properties for mock purposes
    private String identifiedAnomalies;
    private String nutritionalDeficiencies;
    private String riskFactors;

    private LocalDateTime analyzedAt;
}
