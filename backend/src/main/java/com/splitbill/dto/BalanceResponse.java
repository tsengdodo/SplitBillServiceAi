package com.splitbill.dto;

import java.math.BigDecimal;

public record BalanceResponse(Long memberId, String memberName, BigDecimal netBalance) {
}
