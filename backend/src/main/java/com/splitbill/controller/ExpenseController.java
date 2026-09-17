package com.splitbill.controller;

import com.splitbill.dto.ExpenseCreateRequest;
import com.splitbill.dto.ExpenseResponse;
import com.splitbill.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse addExpense(@PathVariable Long groupId, @Valid @RequestBody ExpenseCreateRequest request) {
        return expenseService.addExpense(groupId, request);
    }

    @GetMapping
    public List<ExpenseResponse> listExpenses(@PathVariable Long groupId) {
        return expenseService.listExpenses(groupId);
    }

    @DeleteMapping("/{expenseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExpense(@PathVariable Long groupId, @PathVariable Long expenseId) {
        expenseService.deleteExpense(groupId, expenseId);
    }
}
