package com.minibank.dto;

import java.math.BigDecimal;

public record BalanceResponse(long accountId, BigDecimal balance) {
}
