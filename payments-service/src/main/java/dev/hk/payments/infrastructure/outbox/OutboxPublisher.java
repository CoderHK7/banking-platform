package dev.hk.payments.infrastructure.outbox;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, JsonNode> kafkaTemplate; // ✅ JsonNode template
    private final ObjectMapper objectMapper;

    // map event types to topics
    private String topicFor(String eventType) {
        return switch (eventType) {
            case "TransferInitiated" -> "bank.transfer.initiated";
            default -> throw new IllegalArgumentException("Unknown eventType: " + eventType);
        };
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void publishPending() {
        List<OutboxMessage> pending = outboxEventRepository.findTop50ByStatusOrderByCreatedAtAsc("PENDING");

        for (OutboxMessage msg : pending) {
            try {
                JsonNode json = objectMapper.readTree(msg.getPayload()); // ✅ parse text to JSON node
                String topic = topicFor(msg.getEventType());

                kafkaTemplate.send(topic, msg.getAggregateId(), json);

                msg.setStatus("SENT");
                msg.setSentAt(Instant.now());
                msg.setLastError(null);
            } catch (Exception e) {
                msg.setStatus("FAILED");
                msg.setLastError(e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
    }
}
