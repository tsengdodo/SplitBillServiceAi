package com.splitbill.dto;

import com.splitbill.entity.SplitType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record ExpenseCreateRequest(
        @NotBlank @Size(max = 200) String description,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @NotNull Long payerId,
        @NotNull SplitType splitType,
        List<Long> participantIds,
        List<ShareRequest> shares
) {
}
