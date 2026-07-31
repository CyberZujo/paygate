package com.example.connectit.paymentgw.service;

import com.example.connectit.paymentgw.domain.Payment;
import com.example.connectit.paymentgw.domain.PaymentStatus;
import com.example.connectit.paymentgw.dto.CreatePaymentRequest;
import com.example.connectit.paymentgw.dto.PaymentResponse;
import com.example.connectit.paymentgw.dto.RefundPaymentRequest;
import com.example.connectit.paymentgw.exception.InvalidPaymentStateException;
import com.example.connectit.paymentgw.exception.PaymentNotFoundException;
import com.example.connectit.paymentgw.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;

    private Payment savedPayment;

    @BeforeEach
    void setUp() {
        savedPayment = Payment.builder()
                .id(1L)
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .merchantId("merchant-1")
                .description("Test payment")
                .status(PaymentStatus.CREATED)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    void create_savesPaymentWithCreatedStatus() {
        when(paymentRepository.save(any(Payment.class))).thenReturn(savedPayment);

        PaymentResponse response = paymentService.create(
                new CreatePaymentRequest(new BigDecimal("100.00"), "USD", "merchant-1", "Test payment"));

        assertThat(response.status()).isEqualTo(PaymentStatus.CREATED);
        assertThat(response.amount()).isEqualByComparingTo("200.00");
    }

    @Test
    void authorize_transitionsFromCreatedToAuthorized() {
        Payment authorized = paymentWithStatus(PaymentStatus.AUTHORIZED);
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(savedPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(authorized);

        PaymentResponse response = paymentService.authorize(1L);

        assertThat(response.status()).isEqualTo(PaymentStatus.AUTHORIZED);
    }

    @Test
    void authorize_throwsWhenNotCreated() {
        savedPayment.setStatus(PaymentStatus.AUTHORIZED);
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(savedPayment));

        assertThatThrownBy(() -> paymentService.authorize(1L))
                .isInstanceOf(InvalidPaymentStateException.class);
    }

    @Test
    void capture_transitionsFromAuthorizedToCaptured() {
        savedPayment.setStatus(PaymentStatus.AUTHORIZED);
        Payment captured = paymentWithStatus(PaymentStatus.CAPTURED);
        captured.setCapturedAmount(savedPayment.getAmount());
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(savedPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(captured);

        PaymentResponse response = paymentService.capture(1L);

        assertThat(response.status()).isEqualTo(PaymentStatus.CAPTURED);
        assertThat(response.capturedAmount()).isEqualByComparingTo("100.00");
    }

    @Test
    void capture_throwsWhenNotAuthorized() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(savedPayment));

        assertThatThrownBy(() -> paymentService.capture(1L))
                .isInstanceOf(InvalidPaymentStateException.class);
    }

    @Test
    void capture_throwsWhenPaymentNotFound() {
        when(paymentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.capture(99L))
                .isInstanceOf(PaymentNotFoundException.class);
    }

    @Test
    void refund_transitionsFromCapturedToRefunded() {
        savedPayment.setStatus(PaymentStatus.CAPTURED);
        savedPayment.setCapturedAmount(new BigDecimal("100.00"));
        Payment refunded = paymentWithStatus(PaymentStatus.REFUNDED);
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(savedPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(refunded);

        PaymentResponse response = paymentService.refund(1L, new RefundPaymentRequest(new BigDecimal("100.00")));

        assertThat(response.status()).isEqualTo(PaymentStatus.REFUNDED);
    }

    @Test
    void refund_throwsWhenNotCaptured() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(savedPayment));

        assertThatThrownBy(() -> paymentService.refund(1L, new RefundPaymentRequest(new BigDecimal("50.00"))))
                .isInstanceOf(InvalidPaymentStateException.class);
    }

    @Test
    void refund_throwsWhenAmountExceedsCaptured() {
        savedPayment.setStatus(PaymentStatus.CAPTURED);
        savedPayment.setCapturedAmount(new BigDecimal("100.00"));
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(savedPayment));

        assertThatThrownBy(() -> paymentService.refund(1L, new RefundPaymentRequest(new BigDecimal("110.00"))))
                .isInstanceOf(InvalidPaymentStateException.class)
                .hasMessageContaining("exceeds captured amount");
    }

    @Test
    void refund_throwsWhenAmountIsZero() {
        savedPayment.setStatus(PaymentStatus.CAPTURED);
        savedPayment.setCapturedAmount(new BigDecimal("100.00"));
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(savedPayment));

        assertThatThrownBy(() -> paymentService.refund(1L, new RefundPaymentRequest(BigDecimal.ZERO)))
                .isInstanceOf(InvalidPaymentStateException.class)
                .hasMessageContaining("must be positive");
    }

    @Test
    void getById_throwsWhenPaymentNotFound() {
        when(paymentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.getById(99L))
                .isInstanceOf(PaymentNotFoundException.class);
    }

    private Payment paymentWithStatus(PaymentStatus status) {
        return Payment.builder()
                .id(1L)
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .merchantId("merchant-1")
                .status(status)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }
}
