package com.fintech.wallet.service;

import com.fintech.wallet.dto.event.TransferCompletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, TransferCompletedEvent> kafkaTemplate;

    public void sendTransferCompletedEvent(TransferCompletedEvent event) {
        kafkaTemplate.send("transfer-completed-topic", event);
    }
}