package com.splitbill.dto;

import java.math.BigDecimal;

public record SettlementResponse(
        Long fromMemberId,
        String fromMemberName,
        Long toMemberId,
        String toMemberName,
        BigDecimal amount
) {
}
