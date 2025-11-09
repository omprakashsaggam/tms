package com.tnt.tenantmanagementsystem.controller;

import com.stripe.model.PaymentIntent;
import com.tnt.tenantmanagementsystem.dto.PaymentDto;
import com.tnt.tenantmanagementsystem.entity.PaymentMethod;
import com.tnt.tenantmanagementsystem.entity.PaymentStatus;
import com.tnt.tenantmanagementsystem.service.PaymentService;
import com.tnt.tenantmanagementsystem.service.StripeService;
import com.tnt.tenantmanagementsystem.service.TenantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@RequestMapping("/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentPageController {

    private final StripeService stripeService;
    private final TenantService tenantService;
    private final PaymentService paymentService;

    @GetMapping("/stripe/create")
    public String createStripePayment(@RequestParam Long tenant, Authentication authentication) {
        try {
            var tenantDto = tenantService.getTenantById(tenant);

            // Verify the tenant matches the authenticated user
            var currentTenant = tenantService.getTenantByUsername(authentication.getName());
            if (!currentTenant.getId().equals(tenant)) {
                log.warn("Unauthorized payment attempt: user {} tried to pay for tenant {}",
                    authentication.getName(), tenant);
                return "redirect:/dashboard?error=unauthorized";
            }

            // Check if monthly rent is set
            if (tenantDto.getMonthlyRent() == null || tenantDto.getMonthlyRent() <= 0) {
                log.error("Monthly rent not set for tenant: {}", tenant);
                return "redirect:/dashboard?error=rent_not_set";
            }

            // Generate Stripe Checkout Session and get the hosted payment URL
            String stripePaymentUrl = stripeService.createPaymentLink(
                tenantDto.getId(),
                tenantDto.getMonthlyRent(),
                "Rent Payment - " + tenantDto.getFirstName() + " " + tenantDto.getLastName()
            );

            log.info("Redirecting tenant {} to Stripe payment URL", tenant);

            // Redirect directly to Stripe's hosted payment page
            return "redirect:" + stripePaymentUrl;

        } catch (Exception e) {
            log.error("Error creating Stripe payment for tenant: {}", tenant, e);
            return "redirect:/dashboard?error=payment_creation_failed";
        }
    }

    @GetMapping("/success")
    public String paymentSuccess(@RequestParam(name = "session_id") String sessionId,
                                 @RequestParam(name = "tenant_id") Long tenantId,
                                 Authentication authentication) {
        try {
            // Retrieve the session to verify payment
            var session = stripeService.retrieveCheckoutSession(sessionId);

            if ("paid".equals(session.getPaymentStatus())) {
                // Get tenant info
                var tenantDto = tenantService.getTenantById(tenantId);

                // Record payment in database
                PaymentDto paymentDto = new PaymentDto();
                paymentDto.setTenantId(tenantId);
                paymentDto.setAmount(tenantDto.getMonthlyRent());
                paymentDto.setPaymentDate(LocalDate.now());

                // Calculate due date based on move-in date
                if (tenantDto.getMoveInDate() != null) {
                    LocalDate moveIn = tenantDto.getMoveInDate();
                    int dueDay = moveIn.getDayOfMonth();
                    LocalDate today = LocalDate.now();
                    LocalDate dueDate = LocalDate.of(today.getYear(), today.getMonth(),
                        Math.min(dueDay, today.lengthOfMonth()));
                    if (today.getDayOfMonth() > dueDay) {
                        dueDate = dueDate.plusMonths(1);
                    }
                    paymentDto.setDueDate(dueDate);
                } else {
                    paymentDto.setDueDate(LocalDate.now());
                }

                paymentDto.setStatus(PaymentStatus.PAID);
                paymentDto.setPaymentMethod(PaymentMethod.CREDIT_CARD);
                paymentDto.setTransactionId(sessionId);
                paymentDto.setNotes("Online payment via Stripe Checkout - Session: " + sessionId);

                paymentService.createPayment(paymentDto);

                log.info("Payment recorded successfully for tenant: {} with session: {}", tenantId, sessionId);

                return "redirect:/dashboard?payment=success";
            } else {
                log.warn("Payment not completed for session: {}", sessionId);
                return "redirect:/dashboard?payment=incomplete";
            }

        } catch (Exception e) {
            log.error("Error processing payment success for session: {}", sessionId, e);
            return "redirect:/dashboard?error=payment_processing_failed";
        }
    }

    @PostMapping("/stripe/confirm")
    @ResponseBody
    public String confirmPayment(@RequestParam String paymentIntentId,
                                 @RequestParam Long tenantId,
                                 Authentication authentication) {
        try {
            var tenantDto = tenantService.getTenantById(tenantId);

            // Verify the tenant matches the authenticated user
            var currentTenant = tenantService.getTenantByUsername(authentication.getName());
            if (!currentTenant.getId().equals(tenantId)) {
                return "{\"error\": \"Unauthorized\"}";
            }

            // Retrieve PaymentIntent to verify it's successful
            PaymentIntent intent = stripeService.retrievePaymentIntent(paymentIntentId);

            if ("succeeded".equals(intent.getStatus())) {
                // Record payment in database
                PaymentDto paymentDto = new PaymentDto();
                paymentDto.setTenantId(tenantId);
                paymentDto.setAmount(tenantDto.getMonthlyRent());
                paymentDto.setPaymentDate(LocalDate.now());
                paymentDto.setDueDate(LocalDate.now());
                paymentDto.setStatus(PaymentStatus.PAID);
                paymentDto.setPaymentMethod(PaymentMethod.CREDIT_CARD);
                paymentDto.setTransactionId(paymentIntentId);
                paymentDto.setNotes("Online payment via Stripe");

                paymentService.createPayment(paymentDto);

                return "{\"success\": true}";
            }

            return "{\"error\": \"Payment not successful\"}";
        } catch (Exception e) {
            log.error("Error confirming payment", e);
            return "{\"error\": \"" + e.getMessage() + "\"}";
        }
    }

    @GetMapping("/pay/{tenantId}")
    public String showPaymentPage(@PathVariable Long tenantId, Model model, Authentication authentication) {
        try {
            var tenantDto = tenantService.getTenantById(tenantId);

            // Verify the tenant matches the authenticated user
            var currentTenant = tenantService.getTenantByUsername(authentication.getName());
            if (!currentTenant.getId().equals(tenantId)) {
                return "redirect:/dashboard?error=unauthorized";
            }

            model.addAttribute("tenant", tenantDto);
            return "payment-page";
        } catch (Exception e) {
            log.error("Error loading payment page", e);
            return "redirect:/dashboard?error=payment_page_error";
        }
    }
}

