package dev.hk.payments.infrastructure.kafka.listener;

import dev.hk.payments.application.TransferApplicationService;
import dev.hk.payments.infrastructure.kafka.event.LedgerPostedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LedgerPostedListener {

    private final TransferApplicationService transferApplicationService;

    @KafkaListener(
            topics = "bank.ledger.posted",
            containerFactory = "ledgerPostedKafkaListenerContainerFactory"
    )
    public void onMessage(LedgerPostedEvent event) {
        System.out.println("✅ PAYMENTS RECEIVED LedgerPostedEvent: " + event.getTransferId());
        transferApplicationService.markSuccess(event.getTransferId());
    }
}
