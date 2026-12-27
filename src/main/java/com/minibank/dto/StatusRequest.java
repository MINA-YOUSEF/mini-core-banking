package com.minibank.dto;

import com.minibank.model.AccountStatus;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull AccountStatus status) {
}
