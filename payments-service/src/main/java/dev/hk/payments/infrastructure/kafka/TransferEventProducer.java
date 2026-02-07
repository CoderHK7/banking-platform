package dev.hk.payments.infrastructure.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransferEventProducer {

    public static final String TOPIC_TRANSFER_INITIATED = "bank.transfer.initiated";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishTransferInitiatedJson(String key, String jsonPayload) {
        kafkaTemplate.send(TOPIC_TRANSFER_INITIATED, key, jsonPayload);
    }
}
