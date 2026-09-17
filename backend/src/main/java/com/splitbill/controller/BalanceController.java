package com.splitbill.controller;

import com.splitbill.dto.BalanceResponse;
import com.splitbill.dto.SettlementResponse;
import com.splitbill.service.BalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}")
@RequiredArgsConstructor
public class BalanceController {

    private final BalanceService balanceService;

    @GetMapping("/balances")
    public List<BalanceResponse> getBalances(@PathVariable Long groupId) {
        return balanceService.getBalances(groupId);
    }

    @GetMapping("/settlements")
    public List<SettlementResponse> getSettlements(@PathVariable Long groupId) {
        return balanceService.getSettlements(groupId);
    }
}
