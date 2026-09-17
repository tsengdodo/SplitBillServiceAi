package com.splitbill.dto;

import com.splitbill.entity.SplitType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ExpenseResponse(
        Long id,
        String description,
        BigDecimal amount,
        Long payerId,
        String payerName,
        SplitType splitType,
        LocalDateTime createdAt,
        List<ShareResponse> shares
) {
}
