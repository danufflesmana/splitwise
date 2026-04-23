package com.example.splitwise.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreatePaymentRequest(
        @NotNull Long fromMemberId,
        @NotNull Long toMemberId,
        @NotNull @Positive BigDecimal amount
) {
}
