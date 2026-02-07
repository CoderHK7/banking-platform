package dev.hk.payments.infrastructure.kafka.listener;

import dev.hk.payments.application.TransferApplicationService;
import dev.hk.payments.infrastructure.kafka.event.LedgerRejectedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LedgerRejectedListener {

    private final TransferApplicationService transferApplicationService;

    @KafkaListener(
            topics = "bank.ledger.rejected",
            containerFactory = "ledgerRejectedKafkaListenerContainerFactory"
    )
    public void onMessage(LedgerRejectedEvent event) {
        System.out.println("❌ PAYMENTS RECEIVED LedgerRejectedEvent: " + event.getTransferId() + " reason=" + event.getReason());
        transferApplicationService.markFailed(event.getTransferId());
    }
}
