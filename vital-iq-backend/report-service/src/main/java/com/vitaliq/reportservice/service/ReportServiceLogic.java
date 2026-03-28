package com.vitaliq.reportservice.service;

import com.vitaliq.reportservice.entity.ReportMetadata;
import com.vitaliq.reportservice.kafka.ReportKafkaProducer;
import com.vitaliq.reportservice.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportServiceLogic {

    private final ReportRepository repository;
    private final ReportKafkaProducer kafkaProducer;

    public ReportMetadata handleUpload(MultipartFile file, String userId) {
        log.info("Mock handling file upload to S3/MinIO for user: " + userId);
        
        // Mock S3 URL generation
        String storedFileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        String mockFileUrl = "https://vitaliq-reports-bucket.s3.amazonaws.com/" + storedFileName;
        
        ReportMetadata metadata = ReportMetadata.builder()
                .userId(userId)
                .originalFileName(file.getOriginalFilename())
                .storedFileName(storedFileName)
                .fileUrl(mockFileUrl)
                .uploadDate(LocalDateTime.now())
                .status(ReportMetadata.ReportStatus.UPLOADED)
                .build();
                
        ReportMetadata saved = repository.save(metadata);
        
        kafkaProducer.sendReportUploadedEvent(saved);
        
        return saved;
    }
    
    public List<ReportMetadata> getUserReports(String userId) {
        return repository.findByUserId(userId);
    }
}
