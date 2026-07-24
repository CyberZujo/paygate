package com.example.connectit.paymentgw.exception;

import com.example.connectit.paymentgw.domain.PaymentStatus;

public class InvalidPaymentStateException extends RuntimeException {

    public InvalidPaymentStateException(PaymentStatus current, PaymentStatus required) {
        super("Cannot proceed: payment is in " + current + " state, expected " + required);
    }

    public InvalidPaymentStateException(String message) {
        super(message);
    }
}
