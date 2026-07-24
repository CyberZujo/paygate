package com.example.connectit.paymentgw.service;

import com.example.connectit.paymentgw.domain.Payment;
import com.example.connectit.paymentgw.domain.PaymentStatus;
import com.example.connectit.paymentgw.dto.CreatePaymentRequest;
import com.example.connectit.paymentgw.dto.PaymentResponse;
import com.example.connectit.paymentgw.dto.RefundPaymentRequest;
import com.example.connectit.paymentgw.exception.InvalidPaymentStateException;
import com.example.connectit.paymentgw.exception.PaymentNotFoundException;
import com.example.connectit.paymentgw.repository.PaymentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public PaymentResponse create(CreatePaymentRequest request) {
        Payment payment = Payment.builder()
                .amount(request.amount())
                .currency(request.currency())
                .merchantId(request.merchantId())
                .description(request.description())
                .status(PaymentStatus.CREATED)
                .build();
        PaymentResponse response = PaymentResponse.from(paymentRepository.save(payment));
        log.info("Payment operation completed: operation=create, paymentId={}, merchantId={}, statusAfter={}, result=success",
                response.id(), response.merchantId(), response.status());
        return response;
    }

    @Transactional(readOnly = true)
    public PaymentResponse getById(Long id) {
        return PaymentResponse.from(findOrThrow(id));
    }

    public PaymentResponse authorize(Long id) {
        Payment payment = findOrThrow(id);
        PaymentStatus statusBefore = payment.getStatus();
        requireStatus(payment, PaymentStatus.CREATED, "authorize");
        payment.setStatus(PaymentStatus.AUTHORIZED);
        PaymentResponse response = PaymentResponse.from(paymentRepository.save(payment));
        log.info("Payment operation completed: operation=authorize, paymentId={}, merchantId={}, statusBefore={}, statusAfter={}, result=success",
                id, payment.getMerchantId(), statusBefore, response.status());
        return response;
    }

    public PaymentResponse capture(Long id) {
        Payment payment = findOrThrow(id);
        PaymentStatus statusBefore = payment.getStatus();
        requireStatus(payment, PaymentStatus.AUTHORIZED, "capture");
        payment.setStatus(PaymentStatus.CAPTURED);
        payment.setCapturedAmount(payment.getAmount());
        PaymentResponse response = PaymentResponse.from(paymentRepository.save(payment));
        log.info("Payment operation completed: operation=capture, paymentId={}, merchantId={}, statusBefore={}, statusAfter={}, result=success",
                id, payment.getMerchantId(), statusBefore, response.status());
        return response;
    }

    public PaymentResponse refund(Long id, RefundPaymentRequest request) {
        Payment payment = findOrThrow(id);
        PaymentStatus statusBefore = payment.getStatus();
        requireStatus(payment, PaymentStatus.CAPTURED, "refund");

        if (request.refundAmount() == null || request.refundAmount().signum() <= 0) {
            log.warn("Payment operation rejected: operation=refund, paymentId={}, merchantId={}, result=failure, reason=invalid-refund-amount",
                    id, payment.getMerchantId());
            throw new InvalidPaymentStateException("Refund amount must be positive");
        }
        if (request.refundAmount().compareTo(payment.getCapturedAmount()) > 0) {
            log.warn("Payment operation rejected: operation=refund, paymentId={}, merchantId={}, result=failure, reason=refund-amount-exceeds-captured",
                    id, payment.getMerchantId());
            throw new InvalidPaymentStateException(
                    "Refund amount " + request.refundAmount() + " exceeds captured amount " + payment.getCapturedAmount());
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        PaymentResponse response = PaymentResponse.from(paymentRepository.save(payment));
        log.info("Payment operation completed: operation=refund, paymentId={}, merchantId={}, statusBefore={}, statusAfter={}, result=success",
                id, payment.getMerchantId(), statusBefore, response.status());
        return response;
    }

    private Payment findOrThrow(Long id) {
        return paymentRepository.findById(id).orElseThrow(() -> {
            log.warn("Payment operation rejected: paymentId={}, result=failure, reason=payment-not-found", id);
            return new PaymentNotFoundException(id);
        });
    }

    private void requireStatus(Payment payment, PaymentStatus required, String operation) {
        if (payment.getStatus() != required) {
            log.warn("Payment operation rejected: operation={}, paymentId={}, merchantId={}, statusBefore={}, result=failure, reason=invalid-state",
                    operation, payment.getId(), payment.getMerchantId(), payment.getStatus());
            throw new InvalidPaymentStateException(payment.getStatus(), required);
        }
    }
}
