package com.splitbill.service;

import com.splitbill.dto.BalanceResponse;
import com.splitbill.dto.SettlementResponse;
import com.splitbill.entity.Expense;
import com.splitbill.entity.ExpenseShare;
import com.splitbill.entity.Group;
import com.splitbill.entity.Member;
import com.splitbill.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BalanceService {

    private final ExpenseRepository expenseRepository;
    private final GroupService groupService;

    public List<BalanceResponse> getBalances(Long groupId) {
        Group group = groupService.findGroupOrThrow(groupId);
        Map<Long, BigDecimal> netByMember = computeNetBalances(group, groupId);

        return group.getMembers().stream()
                .map(m -> new BalanceResponse(m.getId(), m.getName(), netByMember.getOrDefault(m.getId(), BigDecimal.ZERO)))
                .toList();
    }

    public List<SettlementResponse> getSettlements(Long groupId) {
        Group group = groupService.findGroupOrThrow(groupId);
        Map<Long, BigDecimal> netByMember = computeNetBalances(group, groupId);
        Map<Long, String> nameById = new LinkedHashMap<>();
        group.getMembers().forEach(m -> nameById.put(m.getId(), m.getName()));

        List<Balance> creditors = new ArrayList<>();
        List<Balance> debtors = new ArrayList<>();
        for (Map.Entry<Long, BigDecimal> entry : netByMember.entrySet()) {
            BigDecimal value = entry.getValue().setScale(2, RoundingMode.HALF_UP);
            if (value.compareTo(BigDecimal.ZERO) > 0) {
                creditors.add(new Balance(entry.getKey(), value));
            } else if (value.compareTo(BigDecimal.ZERO) < 0) {
                debtors.add(new Balance(entry.getKey(), value.negate()));
            }
        }
        creditors.sort(Comparator.comparing((Balance b) -> b.amount).reversed());
        debtors.sort(Comparator.comparing((Balance b) -> b.amount).reversed());

        List<SettlementResponse> settlements = new ArrayList<>();
        int i = 0, j = 0;
        while (i < debtors.size() && j < creditors.size()) {
            Balance debtor = debtors.get(i);
            Balance creditor = creditors.get(j);
            BigDecimal settleAmount = debtor.amount.min(creditor.amount);

            settlements.add(new SettlementResponse(
                    debtor.memberId, nameById.get(debtor.memberId),
                    creditor.memberId, nameById.get(creditor.memberId),
                    settleAmount
            ));

            debtor.amount = debtor.amount.subtract(settleAmount);
            creditor.amount = creditor.amount.subtract(settleAmount);
            if (debtor.amount.compareTo(BigDecimal.ZERO) == 0) i++;
            if (creditor.amount.compareTo(BigDecimal.ZERO) == 0) j++;
        }
        return settlements;
    }

    private Map<Long, BigDecimal> computeNetBalances(Group group, Long groupId) {
        Map<Long, BigDecimal> netByMember = new LinkedHashMap<>();
        for (Member member : group.getMembers()) {
            netByMember.put(member.getId(), BigDecimal.ZERO);
        }

        List<Expense> expenses = expenseRepository.findByGroupIdOrderByCreatedAtDesc(groupId);
        for (Expense expense : expenses) {
            Long payerId = expense.getPayer().getId();
            netByMember.merge(payerId, expense.getAmount(), BigDecimal::add);
            for (ExpenseShare share : expense.getShares()) {
                Long memberId = share.getMember().getId();
                netByMember.merge(memberId, share.getAmount().negate(), BigDecimal::add);
            }
        }
        return netByMember;
    }

    private static class Balance {
        final Long memberId;
        BigDecimal amount;

        Balance(Long memberId, BigDecimal amount) {
            this.memberId = memberId;
            this.amount = amount;
        }
    }
}
