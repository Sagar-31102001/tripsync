package com.tripsync.expense.repository;

import com.tripsync.expense.entity.ExpenseSplit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseSplitRepository extends JpaRepository<ExpenseSplit, Long> {

    List<ExpenseSplit> findByExpense_Id(Long expenseId);

    List<ExpenseSplit> findByUser_Id(Long userId);

    List<ExpenseSplit> findByExpenseTrip_IdAndUser_Id(Long expenseId, Long userId);

}
