package com.tripsync.expense.repository;

import com.tripsync.expense.entity.PaymentSettlement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentSettlementRepository extends JpaRepository<PaymentSettlement, Long> {

    List<PaymentSettlement> findByTrip_IdOrderBySettleAtDesc(Long tripId);

    List<PaymentSettlement> findByTrip_IdAndPayer_Id(Long tripId, Long payerId);

    List<PaymentSettlement> findByTrip_IdAndPayee_Id(Long tripId, Long payee_id);
}