package com.minibank.model;

import java.time.OffsetDateTime;

public record Customer(long customerId, String fullName, String email, String nationalId,
                       OffsetDateTime createdAt) {
}
