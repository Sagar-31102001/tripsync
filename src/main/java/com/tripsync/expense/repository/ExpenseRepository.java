package com.tripsync.expense.repository;

import com.tripsync.expense.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByTrip_IdOrderByExpenseDateDesc(Long tripId);

    List<Expense> findByPaidById_IdAndTrip_Id(Long userId, Long tripId);

    Optional<Expense> findByIdAndTrip_Id(Long id, Long tripId);
}
