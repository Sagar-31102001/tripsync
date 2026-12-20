package com.tripsync.expense.contoller;

import com.tripsync.common.user_info.CurrentUserProvider;
import com.tripsync.expense.dto.request.CreateExpenseRequest;
import com.tripsync.expense.dto.request.CreateSettlementRequest;
import com.tripsync.expense.dto.response.ExpenseResponse;
import com.tripsync.expense.dto.response.MemberBalanceResponse;
import com.tripsync.expense.dto.response.SettlementResponse;
import com.tripsync.expense.entity.Expense;
import com.tripsync.expense.entity.PaymentSettlement;
import com.tripsync.expense.interfaces.IBalanceService;
import com.tripsync.expense.interfaces.IExpenseService;
import com.tripsync.expense.interfaces.IPaymentSettlementService;
import com.tripsync.trip.repository.TripMemberRepository;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips/{tripId}")
@RequiredArgsConstructor
public class ExpenseController {

    private final IExpenseService expenseService;
    private final IPaymentSettlementService settlementService;
    private final IBalanceService balanceService;

    private final TripMemberRepository tripMemberRepository;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping("/expense")
    public ResponseEntity<ExpenseResponse> createExpense(
            @PathVariable("tripId") Long tripId,
            @Valid @RequestBody CreateExpenseRequest expenseRequest,
            Authentication authentication) {

        User currentUser = currentUserProvider.getCurrentUser(authentication);

        ExpenseResponse expenseResponse = expenseService.createExpense(tripId, currentUser.getId(), expenseRequest);

        // Alternative ways

        /*return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(expenseResponse);*/

        /*return ResponseEntity
                .created(URI.create("/api/trips/" + tripId + "/expense/" + expenseResponse.id()))
                .body(expenseResponse);*/

        return new ResponseEntity<>(expenseResponse, HttpStatus.CREATED);
    }

    @GetMapping("/balances")
    public ResponseEntity<List<MemberBalanceResponse>> getBalances(
            @PathVariable("tripId") Long tripId, Authentication authentication) {

        User currentUser = currentUserProvider.getCurrentUser(authentication);

        boolean existTripIdAndUserId = tripMemberRepository.existsByTrip_IdAndUser_Id(tripId, currentUser.getId());

        if (!existTripIdAndUserId) {
            ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(balanceService.getBalances(tripId));
    }

    @PostMapping("/settlement")
    public ResponseEntity<SettlementResponse> createSettlement(
            @PathVariable("tripId") Long tripId,
            @Valid @RequestBody CreateSettlementRequest settlementRequest,
            Authentication authentication) {
        User currentUser = currentUserProvider.getCurrentUser(authentication);

        SettlementResponse settlementResponse = settlementService.createSettlement(tripId, currentUser.getId(), settlementRequest);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(settlementResponse);
    }
}