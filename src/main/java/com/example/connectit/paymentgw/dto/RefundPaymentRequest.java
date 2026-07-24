package com.example.connectit.paymentgw.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RefundPaymentRequest(
        @NotNull @DecimalMin("0.01") BigDecimal refundAmount
) {}
