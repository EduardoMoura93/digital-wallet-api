package com.fintech.wallet.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintech.wallet.domain.AuditLog;
import com.fintech.wallet.dto.event.TransferCompletedEvent;
import com.fintech.wallet.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class KafkaConsumerService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "transfer-completed-topic",
            groupId = "wallet-group"
    )
    public void consume(TransferCompletedEvent event) {

        System.out.println("📩 EVENTO RECEBIDO:");
        System.out.println(event);

        try {
            String payload = objectMapper.writeValueAsString(event);

            AuditLog log = new AuditLog();
            log.setEventType("TRANSFER_COMPLETED");
            log.setPayload(payload);
            log.setCreatedAt(LocalDateTime.now());

            auditLogRepository.save(log);

        } catch (Exception e) {
            throw new RuntimeException("Error processing event", e);
        }
    }
}