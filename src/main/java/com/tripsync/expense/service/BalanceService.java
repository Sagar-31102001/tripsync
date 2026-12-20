package com.tripsync.expense.service;

import com.tripsync.expense.dto.response.MemberBalanceResponse;
import com.tripsync.expense.entity.Expense;
import com.tripsync.expense.entity.ExpenseSplit;
import com.tripsync.expense.entity.PaymentSettlement;
import com.tripsync.expense.interfaces.IBalanceService;
import com.tripsync.expense.repository.ExpenseRepository;
import com.tripsync.expense.repository.ExpenseSplitRepository;
import com.tripsync.expense.repository.PaymentSettlementRepository;
import com.tripsync.trip.entity.TripMember;
import com.tripsync.trip.repository.TripMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BalanceService implements IBalanceService {

    private final TripMemberRepository tripMemberRepository;
    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository splitRepository;
    private final PaymentSettlementRepository settlementRepository;

    @Transactional(readOnly = true)
    @Override
    public List<MemberBalanceResponse> getBalances(Long tripId) {

        List<TripMember> tripMembers = tripMemberRepository.findByTrip_Id(tripId);
        List<Expense> expenses = expenseRepository.findByTrip_IdOrderByExpenseDateDesc(tripId);
        List<PaymentSettlement> settlements = settlementRepository.findByTrip_IdOrderBySettleAtDesc(tripId);

        List<MemberBalanceResponse> memberBalanceResponses = new ArrayList<>();

        for (TripMember member : tripMembers) {
            Long userId = member.getUser().getId();

            BigDecimal totalPaid = expenses.stream()
                    .filter((expense) -> expense.getPaidById().getId().equals(userId))
                    .map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

            List<ExpenseSplit> expenseSplits = splitRepository.findByExpenseTrip_IdAndUser_Id(tripId, userId);

            BigDecimal totalShare = expenseSplits.stream().map(ExpenseSplit::getShareAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal settlementsSent = settlements.stream()
                    .filter(paymentSettlement -> paymentSettlement.getPayer().getId().equals(userId))
                    .map(PaymentSettlement::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal settlementsReceive = settlements.stream()
                    .filter(paymentSettlement -> paymentSettlement.getPayee().getId().equals(userId))
                    .map(PaymentSettlement::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // netBalance = totalPaid - totalShare + settlementsSent - settlementsReceive
            BigDecimal netBalance = totalPaid.subtract(totalShare).add(settlementsSent).subtract(settlementsReceive);

            memberBalanceResponses.add(
                    new MemberBalanceResponse(
                            userId,
                            member.getUser().getFullName(),
                            totalPaid,
                            totalShare,
                            settlementsSent,
                            settlementsReceive,
                            netBalance
                    )
            );
        }

        return memberBalanceResponses;
    }
}
