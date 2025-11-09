package com.tnt.tenantmanagementsystem.controller;

import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.stripe.model.PaymentIntent;
import com.tnt.tenantmanagementsystem.dto.StripePaymentRequest;
import com.tnt.tenantmanagementsystem.dto.StripePaymentResponse;
import com.tnt.tenantmanagementsystem.entity.Payment;
import com.tnt.tenantmanagementsystem.entity.PaymentMethod;
import com.tnt.tenantmanagementsystem.entity.PaymentStatus;
import com.tnt.tenantmanagementsystem.entity.Tenant;
import com.tnt.tenantmanagementsystem.repository.PaymentRepository;
import com.tnt.tenantmanagementsystem.repository.TenantRepository;
import com.tnt.tenantmanagementsystem.service.StripeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/stripe")
@RequiredArgsConstructor
@Slf4j
public class StripePaymentController {

    private final StripeService stripeService;
    private final TenantRepository tenantRepository;
    private final PaymentRepository paymentRepository;

    /**
     * Create a payment intent
     */
    @PostMapping("/payment-intent")
    public ResponseEntity<StripePaymentResponse> createPaymentIntent(@RequestBody StripePaymentRequest request) {
        try {
            // Get tenant information if provided
            String customerId = null;
            String description = request.getDescription();

            if (request.getTenantId() != null) {
                Tenant tenant = tenantRepository.findById(request.getTenantId())
                        .orElseThrow(() -> new RuntimeException("Tenant not found"));

                // Create description with tenant info
                description = String.format("Payment for %s %s - %s",
                        tenant.getFirstName(),
                        tenant.getLastName(),
                        request.getDescription() != null ? request.getDescription() : "Rent Payment");
            }

            // Create payment intent
            PaymentIntent paymentIntent = stripeService.createPaymentIntent(
                    request.getAmount(),
                    request.getCurrency() != null ? request.getCurrency() : "eur",
                    customerId,
                    description
            );

            // Build response
            StripePaymentResponse response = StripePaymentResponse.builder()
                    .paymentIntentId(paymentIntent.getId())
                    .status(paymentIntent.getStatus())
                    .clientSecret(paymentIntent.getClientSecret())
                    .amount(paymentIntent.getAmount())
                    .currency(paymentIntent.getCurrency())
                    .message("Payment intent created successfully")
                    .success(true)
                    .build();

            return ResponseEntity.ok(response);

        } catch (StripeException e) {
            log.error("Stripe error: {}", e.getMessage(), e);
            StripePaymentResponse errorResponse = StripePaymentResponse.builder()
                    .message("Failed to create payment intent: " + e.getMessage())
                    .success(false)
                    .build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            log.error("Error creating payment intent: {}", e.getMessage(), e);
            StripePaymentResponse errorResponse = StripePaymentResponse.builder()
                    .message("Internal error: " + e.getMessage())
                    .success(false)
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Create a direct charge
     */
    @PostMapping("/charge")
    public ResponseEntity<StripePaymentResponse> createCharge(@RequestBody StripePaymentRequest request) {
        try {
            if (request.getToken() == null || request.getToken().isEmpty()) {
                StripePaymentResponse errorResponse = StripePaymentResponse.builder()
                        .message("Payment token is required")
                        .success(false)
                        .build();
                return ResponseEntity.badRequest().body(errorResponse);
            }

            // Get tenant information if provided
            String description = request.getDescription();
            Tenant tenant = null;

            if (request.getTenantId() != null) {
                tenant = tenantRepository.findById(request.getTenantId())
                        .orElseThrow(() -> new RuntimeException("Tenant not found"));

                description = String.format("Payment for %s %s - %s",
                        tenant.getFirstName(),
                        tenant.getLastName(),
                        request.getDescription() != null ? request.getDescription() : "Rent Payment");
            }

            // Create charge
            Charge charge = stripeService.createCharge(
                    request.getToken(),
                    request.getAmount(),
                    request.getCurrency() != null ? request.getCurrency() : "eur",
                    description
            );

            // Save payment to database if charge was successful
            if (charge.getPaid() && tenant != null) {
                Payment payment = Payment.builder()
                        .tenant(tenant)
                        .amount(request.getAmount().doubleValue())
                        .paymentDate(LocalDate.from(LocalDateTime.now()))
                        .status(PaymentStatus.PAID)
                        .paymentMethod(PaymentMethod.CREDIT_CARD)
                        .transactionId(charge.getId())
                        .notes("Stripe payment - " + description)
                        .build();
                paymentRepository.save(payment);
            }

            // Build response
            StripePaymentResponse response = StripePaymentResponse.builder()
                    .chargeId(charge.getId())
                    .status(charge.getStatus())
                    .amount(charge.getAmount())
                    .currency(charge.getCurrency())
                    .message("Payment processed successfully")
                    .success(true)
                    .build();

            return ResponseEntity.ok(response);

        } catch (StripeException e) {
            log.error("Stripe error: {}", e.getMessage(), e);
            StripePaymentResponse errorResponse = StripePaymentResponse.builder()
                    .message("Failed to process payment: " + e.getMessage())
                    .success(false)
                    .build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            log.error("Error processing payment: {}", e.getMessage(), e);
            StripePaymentResponse errorResponse = StripePaymentResponse.builder()
                    .message("Internal error: " + e.getMessage())
                    .success(false)
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Retrieve payment intent status
     */
    @GetMapping("/payment-intent/{id}")
    public ResponseEntity<StripePaymentResponse> getPaymentIntent(@PathVariable String id) {
        try {
            PaymentIntent paymentIntent = stripeService.retrievePaymentIntent(id);

            StripePaymentResponse response = StripePaymentResponse.builder()
                    .paymentIntentId(paymentIntent.getId())
                    .status(paymentIntent.getStatus())
                    .amount(paymentIntent.getAmount())
                    .currency(paymentIntent.getCurrency())
                    .message("Payment intent retrieved successfully")
                    .success(true)
                    .build();

            return ResponseEntity.ok(response);

        } catch (StripeException e) {
            log.error("Stripe error: {}", e.getMessage(), e);
            StripePaymentResponse errorResponse = StripePaymentResponse.builder()
                    .message("Failed to retrieve payment intent: " + e.getMessage())
                    .success(false)
                    .build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Retrieve charge status
     */
    @GetMapping("/charge/{id}")
    public ResponseEntity<StripePaymentResponse> getCharge(@PathVariable String id) {
        try {
            Charge charge = stripeService.retrieveCharge(id);

            StripePaymentResponse response = StripePaymentResponse.builder()
                    .chargeId(charge.getId())
                    .status(charge.getStatus())
                    .amount(charge.getAmount())
                    .currency(charge.getCurrency())
                    .message("Charge retrieved successfully")
                    .success(true)
                    .build();

            return ResponseEntity.ok(response);

        } catch (StripeException e) {
            log.error("Stripe error: {}", e.getMessage(), e);
            StripePaymentResponse errorResponse = StripePaymentResponse.builder()
                    .message("Failed to retrieve charge: " + e.getMessage())
                    .success(false)
                    .build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }

    /**
     * Refund a charge
     */
    @PostMapping("/refund/{chargeId}")
    public ResponseEntity<StripePaymentResponse> refundCharge(@PathVariable String chargeId) {
        try {
            com.stripe.model.Refund refund = stripeService.refundCharge(chargeId);

            StripePaymentResponse response = StripePaymentResponse.builder()
                    .chargeId(refund.getCharge())
                    .status(refund.getStatus())
                    .amount(refund.getAmount())
                    .currency(refund.getCurrency())
                    .message("Refund processed successfully")
                    .success(true)
                    .build();

            return ResponseEntity.ok(response);

        } catch (StripeException e) {
            log.error("Stripe error: {}", e.getMessage(), e);
            StripePaymentResponse errorResponse = StripePaymentResponse.builder()
                    .message("Failed to process refund: " + e.getMessage())
                    .success(false)
                    .build();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }
    }
}

