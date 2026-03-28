package com.vitaliq.recommendationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AnalysisEvent {
    private Long id;
    private String reportId;
    private String userId;
    private String overallHealthScore;
    private String identifiedAnomalies;
    private String nutritionalDeficiencies;
    private String riskFactors;
}
