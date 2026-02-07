package dev.hk.ledger.infrastructure.kafka.listener;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.hk.ledger.infrastructure.kafka.event.TransferInitiatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransferInitiatedListener {

    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, JsonNode> kafkaTemplate;

    @KafkaListener(topics = "bank.transfer.initiated", groupId = "ledger-service-v3")
    public void onMessage(JsonNode payload) throws Exception {
        // ✅ payload is real JSON (best case)
        TransferInitiatedEvent event = objectMapper.treeToValue(payload, TransferInitiatedEvent.class);
        process(event);
    }

    // If you ever switch consumer to String, keep this method handy:
    // public void onMessage(String payload) throws Exception {
    //     TransferInitiatedEvent event = objectMapper.readValue(payload, TransferInitiatedEvent.class);
    //     process(event);
    // }

    private void process(TransferInitiatedEvent event) throws Exception {
        // For now: always POSTED (you can add validation/insufficient balance later)
        JsonNode posted = objectMapper.createObjectNode()
                .put("transferId", event.getTransferId().toString())
                .put("clientReference", event.getClientReference());

        kafkaTemplate.send("bank.ledger.posted", event.getTransferId().toString(), posted);

        // If failed:
        // JsonNode rejected = objectMapper.createObjectNode()
        //         .put("transferId", event.getTransferId().toString())
        //         .put("clientReference", event.getClientReference())
        //         .put("reason", "SOME_REASON");
        // kafkaTemplate.send("bank.ledger.rejected", event.getTransferId().toString(), rejected);
    }
}
