package com.minibank.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record Transaction(long transactionId, Long fromAccountId, Long toAccountId, BigDecimal amount,
                          TransactionType transactionType, OffsetDateTime createdAt, String description) {
}
