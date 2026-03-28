package com.vitaliq.notificationservice.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.vitaliq.notificationservice.dto.AnalysisEvent;
import com.vitaliq.notificationservice.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationKafkaConsumer {

    private final EmailService emailService;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @KafkaListener(topics = "analysis_completed_topic", groupId = "notification_group")
    public void consumeAnalysisEvent(String message) {
        try {
            log.info("Consumed Analysis Completed Event for Notification: {}", message);
            AnalysisEvent event = objectMapper.readValue(message, AnalysisEvent.class);
            emailService.sendAnalysisCompletedEmail(event);
        } catch (Exception e) {
            log.error("Error processing analysis event for notification", e);
        }
    }
}
