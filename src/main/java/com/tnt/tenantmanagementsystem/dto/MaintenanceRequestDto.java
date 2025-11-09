package com.tnt.tenantmanagementsystem.dto;

import com.tnt.tenantmanagementsystem.entity.Priority;
import com.tnt.tenantmanagementsystem.entity.RequestStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MaintenanceRequestDto {
    private Long id;

    @NotNull
    private Long tenantId;

    @NotNull
    private Long propertyId;

    private String tenantName;
    private String propertyName;

    @NotBlank
    private String title;

    private String description;
    private Priority priority;
    private RequestStatus status;
    private LocalDateTime resolvedAt;
    private LocalDateTime createdAt;

    private String imageUrl;

    private String imagePublicId;
}

