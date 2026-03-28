package com.vitaliq.analysisservice.kafka;

import com.vitaliq.analysisservice.entity.BloodAnalysisResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalysisKafkaProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TOPIC = "analysis_completed_topic";

    public void sendAnalysisCompletedEvent(BloodAnalysisResult result) {
        log.info("Producing Analysis Completed Event for report: {}", result.getReportId());
        this.kafkaTemplate.send(TOPIC, result.getUserId(), result);
    }
}
