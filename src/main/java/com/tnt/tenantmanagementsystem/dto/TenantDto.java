package com.tnt.tenantmanagementsystem.dto;

import com.tnt.tenantmanagementsystem.entity.TenantStatus;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class TenantDto {
    private Long id;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String phoneNumber;

    private String idProof;
    private Long propertyId;
    private String propertyName;
    private LocalDate moveInDate;
    private LocalDate moveOutDate;
    private TenantStatus status;
    private Boolean enabled; // For reports - indicates if tenant is active

    @Positive
    private Double depositAmount;

    @Positive
    private Double monthlyRent;

    private String profileImageUrl;

    private String idProofImageUrl;
}

