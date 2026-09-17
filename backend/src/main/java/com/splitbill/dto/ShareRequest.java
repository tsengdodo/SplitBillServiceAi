package com.splitbill.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ShareRequest(@NotNull Long memberId, @NotNull BigDecimal amount) {
}
