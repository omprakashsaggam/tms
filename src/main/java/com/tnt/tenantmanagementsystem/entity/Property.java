package com.tnt.tenantmanagementsystem.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "properties")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Property {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String propertyName;

    @Column(nullable = false)
    private String address;

    private String city;
    private String state;
    private String zipCode;

    @Enumerated(EnumType.STRING)
    private PropertyType propertyType;

    private Integer numberOfRooms;
    private Integer bedrooms;
    private Integer bathrooms;
    private Double area;
    private Double rentAmount;

    @Enumerated(EnumType.STRING)
    private PropertyStatus status;

    // Long description for property details
    @Column(columnDefinition = "TEXT")
    private String description;

    // Features and amenities
    @Column(columnDefinition = "TEXT")
    private String features; // Comma-separated list of features

    // Property images - stored as JSON array of URLs
    @Column(columnDefinition = "TEXT")
    private String imageUrls; // JSON array: ["url1", "url2", "url3"]

    @Column(columnDefinition = "TEXT")
    private String imagePublicIds; // JSON array: ["id1", "id2", "id3"]

    // Main/Featured image (for backward compatibility and quick display)
    @Column(columnDefinition = "TEXT")
    private String imageUrl;

    @Column(columnDefinition = "TEXT")
    private String imagePublicId;

    // Additional property details
    private Integer yearBuilt;
    private Boolean furnished;
    private Boolean petsAllowed;
    private Boolean parkingAvailable;
    private Integer parkingSpots;

    // Tenant capacity management
    @Column(nullable = false)
    private Integer maxTenants = 1;

    @Column(nullable = false)
    private Integer currentTenantCount = 0;

    @OneToMany(mappedBy = "property", cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Tenant> tenants = new ArrayList<>();

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (maxTenants == null) {
            maxTenants = 1;
        }
        if (currentTenantCount == null) {
            currentTenantCount = 0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @PostLoad
    protected void onLoad() {
        if (maxTenants == null) {
            maxTenants = 1;
        }
        if (currentTenantCount == null) {
            currentTenantCount = 0;
        }
    }

    // Helper method to check availability
    public boolean isAvailable() {
        return currentTenantCount < maxTenants;
    }

    // Helper method to get available slots
    public Integer getAvailableSlots() {
        return maxTenants - currentTenantCount;
    }
}

