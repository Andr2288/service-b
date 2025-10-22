package com.lab.serviceb.service;

/*
    @project   service-b
    @class     KafkaConsumerService
    @version   1.0.0
    @since     23.10.2025 - 00:03
*/

import com.lab.serviceb.dto.BatchRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaConsumerService {

    private final MessageProcessor messageProcessor;

    @KafkaListener(topics = "sms-topic", groupId = "sms-processor-group")
    public void consumeMessage(BatchRequest batchRequest) {
        log.info("Received message from Kafka: runId={}, channel={}, count={}",
                batchRequest.getRunId(),
                batchRequest.getChannel(),
                batchRequest.getMessages().size());

        try {
            messageProcessor.processBatch(batchRequest);
        } catch (Exception e) {
            log.error("Error processing Kafka message: {}", e.getMessage(), e);
        }
    }
}