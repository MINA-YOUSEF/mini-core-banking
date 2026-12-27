package com.minibank.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record Account(long accountId, long customerId, String accountNumber, BigDecimal balance,
                      AccountStatus status, OffsetDateTime createdAt) {

    public boolean isActive() {
        return status == AccountStatus.ACTIVE;
    }

    public boolean canCover(BigDecimal amount) {
        return balance.compareTo(amount) >= 0;
    }
}
