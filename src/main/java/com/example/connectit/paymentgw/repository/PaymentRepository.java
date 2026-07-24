package com.example.connectit.paymentgw.repository;

import com.example.connectit.paymentgw.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {}
