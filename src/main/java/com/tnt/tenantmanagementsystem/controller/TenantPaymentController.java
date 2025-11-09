package com.tnt.tenantmanagementsystem.controller;

import com.tnt.tenantmanagementsystem.dto.PaymentDto;
import com.tnt.tenantmanagementsystem.service.PaymentService;
import com.tnt.tenantmanagementsystem.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/tenant")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TENANT')")
public class TenantPaymentController {

    private final PaymentService paymentService;
    private final TenantService tenantService;

    @GetMapping("/my-payments")
    public String myPayments(Authentication authentication, Model model) {
        // Get the logged-in user's username
        String username = authentication.getName();

        // Get tenant by username
        var tenant = tenantService.getTenantByUsername(username);

        if (tenant != null) {
            // Get all payments for this tenant
            List<PaymentDto> payments = paymentService.getPaymentsByTenantId(tenant.getId());
            model.addAttribute("payments", payments);
            model.addAttribute("tenantName", tenant.getFirstName() + " " + tenant.getLastName());
        }

        return "tenant/my-payments";
    }
}

