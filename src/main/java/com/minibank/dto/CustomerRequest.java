package com.minibank.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
        @NotBlank @Size(max = 100)
        String fullName,
        @NotBlank @Email @Size(max = 150)
        String email,
        @NotBlank @Pattern(regexp = "[0-9A-Za-z]{6,20}", message = "must be 6-20 letters or digits")
        String nationalId) {
}
