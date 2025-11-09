package com.tnt.tenantmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StripePaymentResponse {
    private String paymentIntentId;
    private String chargeId;
    private String status;
    private String clientSecret;
    private Long amount;
    private String currency;
    private String message;
    private boolean success;
}

