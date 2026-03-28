package com.vitaliq.recommendationservice.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.vitaliq.recommendationservice.dto.AnalysisEvent;
import com.vitaliq.recommendationservice.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationKafkaConsumer {

    private final RecommendationService recommendationService;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @KafkaListener(topics = "analysis_completed_topic", groupId = "recommendation_group")
    public void consumeAnalysisEvent(String message) {
        try {
            log.info("Consumed Analysis Event: {}", message);
            AnalysisEvent event = objectMapper.readValue(message, AnalysisEvent.class);
            recommendationService.generateRecommendation(event);
        } catch (Exception e) {
            log.error("Error processing analysis event", e);
        }
    }
}
