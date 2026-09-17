package com.splitbill.service;

import com.splitbill.dto.ExpenseCreateRequest;
import com.splitbill.dto.ExpenseResponse;
import com.splitbill.dto.ShareRequest;
import com.splitbill.dto.ShareResponse;
import com.splitbill.entity.Expense;
import com.splitbill.entity.ExpenseShare;
import com.splitbill.entity.Group;
import com.splitbill.entity.Member;
import com.splitbill.entity.SplitType;
import com.splitbill.exception.BadRequestException;
import com.splitbill.exception.ResourceNotFoundException;
import com.splitbill.repository.ExpenseRepository;
import com.splitbill.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final MemberRepository memberRepository;
    private final GroupService groupService;

    public ExpenseResponse addExpense(Long groupId, ExpenseCreateRequest request) {
        Group group = groupService.findGroupOrThrow(groupId);

        Member payer = group.getMembers().stream()
                .filter(m -> m.getId().equals(request.payerId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("付款人不屬於此群組 id=" + request.payerId()));

        Expense expense = new Expense();
        expense.setGroup(group);
        expense.setDescription(request.description());
        expense.setAmount(request.amount());
        expense.setPayer(payer);
        expense.setSplitType(request.splitType());

        List<ExpenseShare> shares = switch (request.splitType()) {
            case EQUAL -> buildEqualShares(expense, group, request);
            case CUSTOM -> buildCustomShares(expense, group, request);
        };
        expense.getShares().addAll(shares);

        Expense saved = expenseRepository.save(expense);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> listExpenses(Long groupId) {
        groupService.findGroupOrThrow(groupId);
        return expenseRepository.findByGroupIdOrderByCreatedAtDesc(groupId).stream()
                .map(this::toResponse)
                .toList();
    }

    public void deleteExpense(Long groupId, Long expenseId) {
        groupService.findGroupOrThrow(groupId);
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("找不到支出 id=" + expenseId));
        if (!expense.getGroup().getId().equals(groupId)) {
            throw new BadRequestException("支出不屬於此群組");
        }
        expenseRepository.delete(expense);
    }

    private List<ExpenseShare> buildEqualShares(Expense expense, Group group, ExpenseCreateRequest request) {
        List<Long> participantIds = request.participantIds();
        if (participantIds == null || participantIds.isEmpty()) {
            throw new BadRequestException("平均分攤需指定至少一位參與成員");
        }

        List<Member> participants = group.getMembers().stream()
                .filter(m -> participantIds.contains(m.getId()))
                .toList();
        if (participants.size() != participantIds.size()) {
            throw new BadRequestException("部分參與成員不屬於此群組");
        }

        int count = participants.size();
        BigDecimal baseShare = request.amount()
                .divide(BigDecimal.valueOf(count), 2, RoundingMode.DOWN);
        BigDecimal distributed = baseShare.multiply(BigDecimal.valueOf(count));
        BigDecimal remainder = request.amount().subtract(distributed);

        List<ExpenseShare> shares = new java.util.ArrayList<>();
        BigDecimal cent = new BigDecimal("0.01");
        for (int i = 0; i < count; i++) {
            BigDecimal amount = baseShare;
            if (remainder.compareTo(BigDecimal.ZERO) > 0) {
                amount = amount.add(cent);
                remainder = remainder.subtract(cent);
            }
            shares.add(new ExpenseShare(expense, participants.get(i), amount));
        }
        return shares;
    }

    private List<ExpenseShare> buildCustomShares(Expense expense, Group group, ExpenseCreateRequest request) {
        List<ShareRequest> shareRequests = request.shares();
        if (shareRequests == null || shareRequests.isEmpty()) {
            throw new BadRequestException("自訂分攤需提供每位成員的金額");
        }

        Map<Long, Member> membersById = group.getMembers().stream()
                .collect(java.util.stream.Collectors.toMap(Member::getId, m -> m));

        BigDecimal total = BigDecimal.ZERO;
        List<ExpenseShare> shares = new java.util.ArrayList<>();
        for (ShareRequest shareRequest : shareRequests) {
            Member member = membersById.get(shareRequest.memberId());
            if (member == null) {
                throw new BadRequestException("成員不屬於此群組 id=" + shareRequest.memberId());
            }
            total = total.add(shareRequest.amount());
            shares.add(new ExpenseShare(expense, member, shareRequest.amount()));
        }

        if (total.setScale(2, RoundingMode.HALF_UP).compareTo(request.amount().setScale(2, RoundingMode.HALF_UP)) != 0) {
            throw new BadRequestException("自訂分攤金額總和須等於支出總額");
        }
        return shares;
    }

    private ExpenseResponse toResponse(Expense expense) {
        List<ShareResponse> shares = expense.getShares().stream()
                .map(s -> new ShareResponse(s.getMember().getId(), s.getMember().getName(), s.getAmount()))
                .toList();
        return new ExpenseResponse(
                expense.getId(),
                expense.getDescription(),
                expense.getAmount(),
                expense.getPayer().getId(),
                expense.getPayer().getName(),
                expense.getSplitType(),
                expense.getCreatedAt(),
                shares
        );
    }
}
