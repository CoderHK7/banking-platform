package dev.hk.ledger.infrastructure.kafka;

import dev.hk.ledger.infrastructure.kafka.event.LedgerPostedEvent;
import dev.hk.ledger.infrastructure.kafka.event.LedgerRejectedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LedgerEventProducer {

    public static final String TOPIC_LEDGER_POSTED = "bank.ledger.posted";
    public static final String TOPIC_LEDGER_REJECTED = "bank.ledger.rejected";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishLedgerPosted(LedgerPostedEvent event) {
        kafkaTemplate.send(TOPIC_LEDGER_POSTED, event.getTransferId().toString(), event);
    }

    public void publishLedgerRejected(LedgerRejectedEvent event) {
        kafkaTemplate.send(TOPIC_LEDGER_REJECTED, event.getTransferId().toString(), event);
    }
}
