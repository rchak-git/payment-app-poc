package com.example.payment.controller;

import com.example.payment.service.PaymentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PaymentPageController {

    private final PaymentService paymentService;

    public PaymentPageController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/payments")
    public String viewPayments(Model model) {
        model.addAttribute("payments", paymentService.getAllPayments());
        return "payments";
    }
}
