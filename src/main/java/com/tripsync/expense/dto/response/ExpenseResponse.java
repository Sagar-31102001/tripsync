package com.tripsync.expense.dto.response;

import com.tripsync.expense.enums.ExpenseCategory;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseResponse(
        Long id,
        Long tripId,
        Long paidById,
        String paidByName,
        String title,
        String description,
        ExpenseCategory expenseCategory,
        BigDecimal amount,
        LocalDate expenseDate) {

}