package com.tnt.tenantmanagementsystem.dto;

import com.tnt.tenantmanagementsystem.entity.PropertyStatus;
import com.tnt.tenantmanagementsystem.entity.PropertyType;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

@Data
public class PropertyDto {
    private Long id;

    @NotBlank
    private String propertyName;

    @NotBlank
    private String address;

    private String city;
    private String state;
    private String zipCode;
    private PropertyType propertyType;

    @Positive
    private Integer numberOfRooms;

    private Integer bedrooms;
    private Integer bathrooms;

    @Positive
    private Double area;

    @Positive
    private Double rentAmount;

    private PropertyStatus status;

    // Long description
    private String description;

    // Features/Amenities
    private String features;

    // Multiple images
    private List<String> imageUrls;
    private List<String> imagePublicIds;

    // Main/Featured image
    private String imageUrl;
    private String imagePublicId;

    // Additional details
    private Integer yearBuilt;
    private Boolean furnished;
    private Boolean petsAllowed;
    private Boolean parkingAvailable;
    private Integer parkingSpots;

    @Positive
    private Integer maxTenants = 1;

    @Min(0)
    private Integer currentTenantCount = 0;

    // Computed fields
    private Boolean available;

    private Integer availableSlots;
}

