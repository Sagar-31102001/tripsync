package com.tripsync.expense.service;

import com.tripsync.expense.dto.request.CreateExpenseRequest;
import com.tripsync.expense.dto.request.ExpenseSplitRequest;
import com.tripsync.expense.dto.response.ExpenseResponse;
import com.tripsync.expense.entity.Expense;
import com.tripsync.expense.entity.ExpenseSplit;
import com.tripsync.expense.interfaces.IExpenseService;
import com.tripsync.expense.repository.ExpenseRepository;
import com.tripsync.expense.repository.ExpenseSplitRepository;
import com.tripsync.trip.entity.Trip;
import com.tripsync.trip.repository.TripMemberRepository;
import com.tripsync.trip.repository.TripRepository;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ExpenseService implements IExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository expenseSplitRepository;
    private final TripRepository tripRepository;
    private final TripMemberRepository tripMemberRepository;
    private final UserRepository userRepository;

    @Transactional
    @Override
    public ExpenseResponse createExpense(Long tripId, Long paidByUserId, CreateExpenseRequest createExpenseRequest) {

        Trip trip = tripRepository.findById(tripId).orElseThrow(() -> new IllegalArgumentException("Trip Not Found"));

        boolean paidByUserIdExist = tripMemberRepository.existsByTrip_IdAndUser_Id(tripId, paidByUserId);

        if (!paidByUserIdExist) {
            throw new IllegalArgumentException("Payment User Is Not A Trip Member");
        }

        BigDecimal splitTotal = BigDecimal.ZERO;
        Set<Long> userIds = new HashSet<>();

        for (ExpenseSplitRequest splitRequest : createExpenseRequest.expenseSplitRequests()) {
            if (splitRequest.shareAmount().signum() < 0) {
                throw new IllegalArgumentException("Split Amount Can't Be Negative");
            }

            boolean userIdDuplicateExist = userIds.add(splitRequest.userId());

            if (!userIdDuplicateExist) {
                throw new IllegalArgumentException("Duplicate User In Expense Splits");
            }

            boolean checkEachSplitUserId = tripMemberRepository.existsByTrip_IdAndUser_Id(tripId, splitRequest.userId());

            if (!checkEachSplitUserId) {
                throw new IllegalArgumentException("Split User Is Not A Trip Member");
            }

            splitTotal = splitTotal.add(splitRequest.shareAmount());
        }

        if (splitTotal.compareTo(createExpenseRequest.amount()) != 0) {
            throw new IllegalArgumentException("Split Amount Must Equal Expense Amount");
        }

        User paidBy = userRepository.findById(paidByUserId)
                .orElseThrow(() -> new IllegalArgumentException("User Not Found"));

        Expense expense = new Expense();

        expense.setTrip(trip);
        expense.setPaidById(paidBy);
        expense.setTitle(createExpenseRequest.title());
        expense.setDescription(createExpenseRequest.description());
        expense.setExpenseCategory(createExpenseRequest.expenseCategory());
        expense.setAmount(createExpenseRequest.amount());
        expense.setExpenseDate(createExpenseRequest.expenseDate());

        // Using Builder
        /*Expense expense = Expense.builder()
                .trip(trip)
                .paidById(paidBy)
                .title(createExpenseRequest.title())
                .description(createExpenseRequest.description())
                .expenseCategory(createExpenseRequest.expenseCategory())
                .amount(createExpenseRequest.amount())
                .expenseDate(createExpenseRequest.expenseDate())
                .build();*/

        Expense saveExpense = expenseRepository.save(expense);

        for (ExpenseSplitRequest splitRequest : createExpenseRequest.expenseSplitRequests()) {

            User splitUser = userRepository.findById(splitRequest.userId())
                    .orElseThrow(() -> new IllegalArgumentException("User Not Found"));

            ExpenseSplit expenseSplit = new ExpenseSplit();
            expenseSplit.setExpense(saveExpense);
            expenseSplit.setUser(splitUser);
            expenseSplit.setShareAmount(splitRequest.shareAmount());
            expenseSplitRepository.save(expenseSplit);
        }

        return new ExpenseResponse(
                saveExpense.getId(),
                saveExpense.getTrip().getId(),
                saveExpense.getPaidById().getId(),
                saveExpense.getPaidById().getFullName(),
                saveExpense.getTitle(),
                saveExpense.getDescription(),
                saveExpense.getExpenseCategory(),
                saveExpense.getAmount(),
                saveExpense.getExpenseDate()
        );
    }
}