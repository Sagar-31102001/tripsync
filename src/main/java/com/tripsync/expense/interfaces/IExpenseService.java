package com.tripsync.expense.interfaces;

import com.tripsync.expense.dto.request.CreateExpenseRequest;
import com.tripsync.expense.dto.response.ExpenseResponse;
import com.tripsync.expense.entity.Expense;

public interface IExpenseService {
   ExpenseResponse createExpense(Long tripId, Long paidByUserId, CreateExpenseRequest createExpenseRequest);
}
