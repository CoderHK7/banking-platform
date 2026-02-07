package dev.hk.payments.domain.policy;

import dev.hk.payments.domain.exception.InvalidTransferException;

public final class TransferRules {

    private TransferRules() {}

    public static void validateAccounts(String from, String to) {
        if (from.equals(to)) {
            throw new InvalidTransferException(
                    "fromAccount and toAccount must be different"
            );
        }
    }
}
