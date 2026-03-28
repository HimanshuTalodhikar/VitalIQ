package com.vitaliq.notificationservice.service;

import com.vitaliq.notificationservice.dto.AnalysisEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EmailService {

    public void sendAnalysisCompletedEmail(AnalysisEvent event) {
        log.info("=================================================");
        log.info("Sending MOCK Email to User: " + event.getUserId());
        log.info("Subject: Your Blood Report Analysis is Ready!");
        log.info("Body: Hello, your report '{}' has been analyzed.", event.getReportId());
        log.info("Your overall health score is: {}", event.getOverallHealthScore());
        log.info("Check your VitalIQ dashboard for details and personalized recommendations.");
        log.info("=================================================");
    }
}
