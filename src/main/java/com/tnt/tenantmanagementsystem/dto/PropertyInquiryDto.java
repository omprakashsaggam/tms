package com.tnt.tenantmanagementsystem.dto;

import com.tnt.tenantmanagementsystem.entity.InquiryStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PropertyInquiryDto {
    private Long id;

    private Long propertyId;
    private String propertyName;

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Phone is required")
    private String phone;

    private String message;

    private InquiryStatus status;

    private LocalDateTime inquiryDate;
    private LocalDateTime respondedDate;

    private String adminNotes;

    private LocalDateTime createdAt;
}

