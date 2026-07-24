package com.example.connectit.paymentgw.dto;

import com.example.connectit.paymentgw.domain.Payment;
import com.example.connectit.paymentgw.domain.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        Long id,
        BigDecimal amount,
        String currency,
        String merchantId,
        String description,
        PaymentStatus status,
        BigDecimal capturedAmount,
        Instant createdAt,
        Instant updatedAt
) {
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getMerchantId(),
                payment.getDescription(),
                payment.getStatus(),
                payment.getCapturedAmount(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}
