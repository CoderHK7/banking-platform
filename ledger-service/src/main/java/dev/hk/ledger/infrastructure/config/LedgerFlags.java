package dev.hk.ledger.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LedgerFlags {

    @Value("${ledger.force-fail:false}")
    private boolean forceFail;

    public boolean isForceFail() {
        return forceFail;
    }
}
