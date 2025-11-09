package com.tnt.tenantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StripePaymentRequest {
    private BigDecimal amount;
    private String currency = "usd";
    private String description;
    private Long tenantId;
    private String paymentMethodId; // For Payment Intent
    private String token; // For direct charge
}

