package com.vitaliq.notificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisEvent {
    private Long id;
    private String reportId;
    private String userId;
    private String overallHealthScore;
}
