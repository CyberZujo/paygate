package com.example.connectit.paymentgw.controller;

import com.example.connectit.paymentgw.common.ApiResponse;
import com.example.connectit.paymentgw.dto.CreatePaymentRequest;
import com.example.connectit.paymentgw.dto.PaymentResponse;
import com.example.connectit.paymentgw.dto.RefundPaymentRequest;
import com.example.connectit.paymentgw.exception.InvalidPaymentStateException;
import com.example.connectit.paymentgw.exception.PaymentNotFoundException;
import com.example.connectit.paymentgw.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PaymentResponse>> create(@Valid @RequestBody CreatePaymentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(paymentService.create(request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PaymentResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.getById(id)));
    }

    @PostMapping("/{id}/authorize")
    public ResponseEntity<ApiResponse<PaymentResponse>> authorize(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.authorize(id)));
    }

    @PostMapping("/{id}/capture")
    public ResponseEntity<ApiResponse<PaymentResponse>> capture(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.capture(id)));
    }

    @PostMapping("/{id}/refund")
    public ResponseEntity<ApiResponse<PaymentResponse>> refund(
            @PathVariable Long id,
            @Valid @RequestBody RefundPaymentRequest request) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.refund(id, request)));
    }

    @ExceptionHandler(PaymentNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(PaymentNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(InvalidPaymentStateException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidState(InvalidPaymentStateException ex) {
        return ResponseEntity.status(HttpStatus.valueOf(422))
                .body(ApiResponse.error(ex.getMessage()));
    }
}
