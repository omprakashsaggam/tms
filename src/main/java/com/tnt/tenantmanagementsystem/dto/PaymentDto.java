package com.tnt.tenantmanagementsystem.dto;

import com.tnt.tenantmanagementsystem.entity.PaymentMethod;
import com.tnt.tenantmanagementsystem.entity.PaymentStatus;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class PaymentDto {
    private Long id;

    @NotNull
    private Long tenantId;

    private String tenantName;
    private String tenantEmail;
    private String tenantPhone;
    private String tenantAddress;

    private Long propertyId;
    private String propertyName;
    private String propertyAddress;

    @Positive
    private Double amount;

    private LocalDate paymentDate;
    private LocalDate dueDate;
    private PaymentStatus status;
    private PaymentMethod paymentMethod;
    private String transactionId;
    private String notes;
}

