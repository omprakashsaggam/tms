package com.tnt.tenantmanagementsystem.service;

import com.stripe.exception.StripeException;
import com.stripe.model.*;
import com.stripe.model.checkout.Session;
import com.stripe.param.*;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class StripeService {

    /**
     * Create a Stripe customer
     */
    public Customer createCustomer(String email, String name) throws StripeException {
        CustomerCreateParams params = CustomerCreateParams.builder()
                .setEmail(email)
                .setName(name)
                .build();

        return Customer.create(params);
    }

    /**
     * Create a payment intent for future payment
     */
    public PaymentIntent createPaymentIntent(BigDecimal amount, String currency, String customerId, String description)
            throws StripeException {
        // Convert amount to cents (Stripe uses smallest currency unit)
        long amountInCents = amount.multiply(new BigDecimal("100")).longValue();

        PaymentIntentCreateParams.Builder paramsBuilder = PaymentIntentCreateParams.builder()
                .setAmount(amountInCents)
                .setCurrency(currency.toLowerCase())
                .setDescription(description);

        if (customerId != null && !customerId.isEmpty()) {
            paramsBuilder.setCustomer(customerId);
        }

        PaymentIntentCreateParams params = paramsBuilder.build();

        PaymentIntent paymentIntent = PaymentIntent.create(params);
        log.info("Payment Intent created: {}", paymentIntent.getId());

        return paymentIntent;
    }

    /**
     * Create a charge (direct payment)
     */
    public Charge createCharge(String token, BigDecimal amount, String currency, String description)
            throws StripeException {
        // Convert amount to cents
        long amountInCents = amount.multiply(new BigDecimal("100")).longValue();

        ChargeCreateParams params = ChargeCreateParams.builder()
                .setAmount(amountInCents)
                .setCurrency(currency.toLowerCase())
                .setSource(token)
                .setDescription(description)
                .build();

        Charge charge = Charge.create(params);
        log.info("Charge created: {}", charge.getId());

        return charge;
    }

    /**
     * Retrieve a payment intent
     */
    public PaymentIntent retrievePaymentIntent(String paymentIntentId) throws StripeException {
        return PaymentIntent.retrieve(paymentIntentId);
    }

    /**
     * Retrieve a charge
     */
    public Charge retrieveCharge(String chargeId) throws StripeException {
        return Charge.retrieve(chargeId);
    }

    /**
     * Cancel a payment intent
     */
    public PaymentIntent cancelPaymentIntent(String paymentIntentId) throws StripeException {
        PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);
        return paymentIntent.cancel();
    }

    /**
     * Create a Stripe Checkout Session - Returns actual Stripe-hosted payment URL
     */
    public String createPaymentLink(Long tenantId, Double amount, String description) {
        try {
            // Convert amount to cents
            long amountInCents = (long) (amount * 100);

            // Create a Checkout Session
            SessionCreateParams params = SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl("http://tms-production-7ea2.up.railway.app/payments/success?session_id={CHECKOUT_SESSION_ID}&tenant_id=" + tenantId)
                .setCancelUrl("http://tms-production-7ea2.up.railway.app/dashboard?payment=cancelled")
                .addLineItem(
                    SessionCreateParams.LineItem.builder()
                        .setPriceData(
                            SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency("eur")
                                .setUnitAmount(amountInCents)
                                .setProductData(
                                    SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                        .setName("Monthly Rent Payment")
                                        .setDescription(description)
                                        .build()
                                )
                                .build()
                        )
                        .setQuantity(1L)
                        .build()
                )
                .putMetadata("tenant_id", String.valueOf(tenantId))
                .putMetadata("description", description)
                .build();

            Session session = Session.create(params);

            log.info("Stripe Checkout Session created: {} for tenant: {}", session.getId(), tenantId);

            // Return the actual Stripe-hosted payment URL
            return session.getUrl();

        } catch (StripeException e) {
            log.error("Failed to create Stripe Checkout Session for tenant: {}", tenantId, e);
            // Fallback to manual payment page
            return "http://localhost:8080/dashboard?error=stripe_session_failed";
        }
    }

    /**
     * Retrieve Checkout Session to verify payment
     */
    public Session retrieveCheckoutSession(String sessionId) throws StripeException {
        return Session.retrieve(sessionId);
    }

    /**
     * Refund a charge
     */
    public com.stripe.model.Refund refundCharge(String chargeId) throws StripeException {
        Map<String, Object> params = new HashMap<>();
        params.put("charge", chargeId);
        return com.stripe.model.Refund.create(params);
    }
}

