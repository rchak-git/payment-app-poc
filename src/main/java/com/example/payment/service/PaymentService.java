package com.example.payment.service;

import com.example.payment.entity.Payment;
import com.example.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment createPayment(String customerName, BigDecimal amount, String scenario) {
        String paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String status = deriveStatus(scenario);

        Payment payment = new Payment(paymentId, customerName, amount, scenario, status);
        return paymentRepository.save(payment);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    private String deriveStatus(String scenario) {
        return switch (scenario.toUpperCase()) {
            case "SUCCESS" -> "SUCCESS";
            case "FAILURE" -> "FAILED";
            case "PENDING" -> "PENDING";
            default -> "UNKNOWN";
        };
    }
}