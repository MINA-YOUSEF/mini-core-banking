package com.minibank.dto;

import com.minibank.model.Customer;

import java.time.OffsetDateTime;

public record CustomerResponse(long customerId, String fullName, String email, String maskedNationalId,
                               OffsetDateTime createdAt) {

    public static CustomerResponse from(Customer c) {
        String id = c.nationalId();
        return new CustomerResponse(c.customerId(), c.fullName(), c.email(),
                "****" + id.substring(id.length() - 4), c.createdAt());
    }
}
