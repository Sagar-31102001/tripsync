package com.tripsync.expense.service;

import com.tripsync.expense.dto.request.CreateSettlementRequest;
import com.tripsync.expense.dto.response.SettlementResponse;
import com.tripsync.expense.entity.PaymentSettlement;
import com.tripsync.expense.interfaces.IPaymentSettlementService;
import com.tripsync.expense.repository.PaymentSettlementRepository;
import com.tripsync.trip.entity.Trip;
import com.tripsync.trip.repository.TripMemberRepository;
import com.tripsync.trip.repository.TripRepository;
import com.tripsync.user.entity.User;
import com.tripsync.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentSettlementService implements IPaymentSettlementService {

    private final PaymentSettlementRepository settlementRepository;
    private final TripRepository tripRepository;
    private final TripMemberRepository tripMemberRepository;
    private final UserRepository userRepository;

    @Transactional
    @Override
    public SettlementResponse createSettlement(Long tripId, Long payerId, CreateSettlementRequest createSettlementRequest) {

        if (payerId.equals(createSettlementRequest.payeeId())) {
            throw new IllegalArgumentException("Payer And Payee Can Not Be Same User.");
        }

        Trip trip = tripRepository.findById(tripId).orElseThrow(() -> new IllegalArgumentException("Trip Not Found."));

        boolean payerIdExist = tripMemberRepository.existsByTrip_IdAndUser_Id(tripId, payerId);
        if (!payerIdExist) {
            throw new IllegalArgumentException("Payer Is Not Member Of This Trip.");
        }

        boolean payeeIdExist = tripMemberRepository.existsByTrip_IdAndUser_Id(tripId, createSettlementRequest.payeeId());
        if (!payeeIdExist) {
            throw new IllegalArgumentException("Payee Is Not Member Of This Trip.");
        }

        User payer = userRepository.findById(payerId)
                .orElseThrow(() -> new IllegalArgumentException("Payer Is Not Found."));
        User payee = userRepository.findById(createSettlementRequest.payeeId())
                .orElseThrow(() -> new IllegalArgumentException("Payee Is Not Found."));

        PaymentSettlement paymentSettlement = PaymentSettlement.builder()
                .trip(trip)
                .payer(payer)
                .payee(payee)
                .amount(createSettlementRequest.amount())
                .settleAt(createSettlementRequest.settleAt())
                .note(createSettlementRequest.note())
                .build();

       PaymentSettlement savedSettlement = settlementRepository.save(paymentSettlement);
        return new SettlementResponse(
                savedSettlement.getId(),
                savedSettlement.getTrip().getId(),
                savedSettlement.getPayer().getId(),
                savedSettlement.getPayer().getFullName(),
                savedSettlement.getPayee().getId(),
                savedSettlement.getPayee().getFullName(),
                savedSettlement.getAmount(),
                savedSettlement.getSettleAt(),
                savedSettlement.getNote()
        );
    }
}
