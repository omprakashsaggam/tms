package com.tnt.tenantmanagementsystem.controller;

import com.tnt.tenantmanagementsystem.dto.PropertyDto;
import com.tnt.tenantmanagementsystem.dto.PropertyInquiryDto;
import com.tnt.tenantmanagementsystem.service.PropertyInquiryService;
import com.tnt.tenantmanagementsystem.service.PropertyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicApiController {

    private final PropertyService propertyService;
    private final PropertyInquiryService inquiryService;

    @GetMapping("/properties")
    public ResponseEntity<List<PropertyDto>> getAllPublicProperties(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Double maxRent,
            @RequestParam(required = false) Integer minBedrooms,
            @RequestParam(required = false) Boolean availableOnly) {

        // Get all properties
        List<PropertyDto> properties = propertyService.getAllProperties();

        // Apply filters
        if (availableOnly != null && availableOnly) {
            properties = properties.stream()
                    .filter(p -> p.getAvailable() != null && p.getAvailable())
                    .collect(Collectors.toList());
        }

        if (status != null && !status.isEmpty()) {
            properties = properties.stream()
                    .filter(p -> p.getStatus() != null && p.getStatus().toString().equalsIgnoreCase(status))
                    .collect(Collectors.toList());
        }

        if (type != null && !type.isEmpty()) {
            properties = properties.stream()
                    .filter(p -> p.getPropertyType() != null && p.getPropertyType().toString().equalsIgnoreCase(type))
                    .collect(Collectors.toList());
        }

        if (city != null && !city.isEmpty()) {
            properties = properties.stream()
                    .filter(p -> p.getCity() != null && p.getCity().equalsIgnoreCase(city))
                    .collect(Collectors.toList());
        }

        if (maxRent != null) {
            properties = properties.stream()
                    .filter(p -> p.getRentAmount() != null && p.getRentAmount() <= maxRent)
                    .collect(Collectors.toList());
        }

        if (minBedrooms != null) {
            properties = properties.stream()
                    .filter(p -> p.getBedrooms() != null && p.getBedrooms() >= minBedrooms)
                    .collect(Collectors.toList());
        }

        return ResponseEntity.ok(properties);
    }

    @GetMapping("/properties/{id}")
    public ResponseEntity<PropertyDto> getPropertyById(@PathVariable Long id) {
        return ResponseEntity.ok(propertyService.getPropertyById(id));
    }

    @PostMapping("/inquiries")
    public ResponseEntity<PropertyInquiryDto> createInquiry(@Valid @RequestBody PropertyInquiryDto dto) {
        PropertyInquiryDto created = inquiryService.createInquiry(dto);
        return ResponseEntity.ok(created);
    }
}

