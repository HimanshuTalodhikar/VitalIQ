package com.vitaliq.reportservice.kafka;

import com.vitaliq.reportservice.entity.ReportMetadata;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportKafkaProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private static final String TOPIC = "report_uploaded_topic";

    public void sendReportUploadedEvent(ReportMetadata reportMetadata) {
        log.info(String.format("Producing report uploaded event -> %s", reportMetadata));
        this.kafkaTemplate.send(TOPIC, reportMetadata.getId(), reportMetadata);
    }
}
