package com.tripsync.expense.interfaces;

import com.tripsync.expense.dto.response.MemberBalanceResponse;

import java.util.List;

public interface IBalanceService {

    List<MemberBalanceResponse> getBalances(Long tripId);
}
