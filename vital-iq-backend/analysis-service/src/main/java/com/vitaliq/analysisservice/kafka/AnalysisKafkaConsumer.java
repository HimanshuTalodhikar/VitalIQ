package com.vitaliq.analysisservice.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.vitaliq.analysisservice.dto.ReportEvent;
import com.vitaliq.analysisservice.service.AnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalysisKafkaConsumer {

    private final AnalysisService analysisService;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @KafkaListener(topics = "report_uploaded_topic", groupId = "analysis_group")
    public void consumeReportEvent(String message) {
        try {
            log.info("Consumed Report Event: {}", message);
            ReportEvent event = objectMapper.readValue(message, ReportEvent.class);
            analysisService.processReportAndGenerateAnalysis(event);
        } catch (Exception e) {
            log.error("Error processing report event", e);
        }
    }
}
