package com.vitaliq.analysisservice.service;

import com.vitaliq.analysisservice.client.GeminiClient;
import com.vitaliq.analysisservice.dto.ReportEvent;
import com.vitaliq.analysisservice.entity.BloodAnalysisResult;
import com.vitaliq.analysisservice.kafka.AnalysisKafkaProducer;
import com.vitaliq.analysisservice.repository.AnalysisResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalysisService {

    private final AnalysisResultRepository repository;
    private final AnalysisKafkaProducer producer;
    private final GeminiClient geminiClient;

    public void processReportAndGenerateAnalysis(ReportEvent event) {
        log.info("Processing report via Gemini AI for file: {}", event.getStoredFileName());
        
        BloodAnalysisResult result = geminiClient.analyzeBloodReport(event);

        BloodAnalysisResult saved = repository.save(result);
        log.info("Analysis saved for report: {}", event.getId());
        
        producer.sendAnalysisCompletedEvent(saved);
    }

    public List<BloodAnalysisResult> getUserAnalyses(String userId) {
        return repository.findByUserId(userId);
    }

    public BloodAnalysisResult getAnalysisByReportId(String reportId) {
        return repository.findByReportId(reportId);
    }
}
