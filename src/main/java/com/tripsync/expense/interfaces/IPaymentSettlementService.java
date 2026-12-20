package com.tripsync.expense.interfaces;

import com.tripsync.expense.dto.request.CreateSettlementRequest;
import com.tripsync.expense.dto.response.SettlementResponse;
import com.tripsync.expense.entity.PaymentSettlement;

public interface IPaymentSettlementService {

    SettlementResponse createSettlement(Long tripId, Long payerId, CreateSettlementRequest createSettlementRequest);
}
