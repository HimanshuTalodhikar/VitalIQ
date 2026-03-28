package com.vitaliq.reportservice.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "reports")
public class ReportMetadata {
    
    @Id
    private String id;
    
    private String userId; // The ID of the user uploading the report
    
    private String originalFileName;
    private String storedFileName;
    private String fileUrl; // In a real scenario, this is the S3 URL
    
    private LocalDateTime uploadDate;
    
    private ReportStatus status;
    
    public enum ReportStatus {
        UPLOADED,
        ANALYSIS_IN_PROGRESS,
        ANALYZED,
        FAILED
    }
}
