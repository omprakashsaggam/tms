package com.tnt.tenantmanagementsystem.controller;

import com.tnt.tenantmanagementsystem.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping
    public String listPayments(Model model) {
        // Don't load data here - let DataTables handle it via AJAX /api/payments
        return "payments/list";
    }

    @GetMapping("/create")
    public String createPaymentForm() {
        return "payments/create";
    }

    @GetMapping("/{id}")
    public String viewPayment(@PathVariable Long id, Model model) {
        model.addAttribute("payment", paymentService.getPaymentById(id));
        return "payments/view";
    }

    @GetMapping("/stripe")
    public String stripePaymentForm() {
        return "payments/stripe";
    }
}
