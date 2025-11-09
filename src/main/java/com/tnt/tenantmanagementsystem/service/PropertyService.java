package com.tnt.tenantmanagementsystem.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tnt.tenantmanagementsystem.dto.PropertyDto;
import com.tnt.tenantmanagementsystem.entity.Property;
import com.tnt.tenantmanagementsystem.entity.PropertyStatus;
import com.tnt.tenantmanagementsystem.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public PropertyDto createProperty(PropertyDto dto) {
        Property property = new Property();
        mapDtoToEntity(dto, property);
        Property savedProperty = propertyRepository.save(property);
        return mapEntityToDto(savedProperty);
    }

    @Transactional
    public PropertyDto updateProperty(Long id, PropertyDto dto) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        mapDtoToEntity(dto, property);
        Property updatedProperty = propertyRepository.save(property);
        return mapEntityToDto(updatedProperty);
    }

    public PropertyDto getPropertyById(Long id) {
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found"));
        return mapEntityToDto(property);
    }

    public List<PropertyDto> getAllProperties() {
        return propertyRepository.findAll().stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    public List<PropertyDto> getPropertiesByStatus(PropertyStatus status) {
        return propertyRepository.findByStatus(status).stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    public List<PropertyDto> getPropertiesByCity(String city) {
        return propertyRepository.findByCity(city).stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteProperty(Long id) {
        if (!propertyRepository.existsById(id)) {
            throw new RuntimeException("Property not found");
        }
        propertyRepository.deleteById(id);
    }

    @Transactional
    public void incrementTenantCount(Long propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        if (property.getCurrentTenantCount() >= property.getMaxTenants()) {
            throw new RuntimeException("Property is at full capacity");
        }

        property.setCurrentTenantCount(property.getCurrentTenantCount() + 1);

        // Update property status if now full
        if (!property.isAvailable()) {
            property.setStatus(PropertyStatus.OCCUPIED);
        }

        propertyRepository.save(property);
    }

    @Transactional
    public void decrementTenantCount(Long propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        if (property.getCurrentTenantCount() > 0) {
            property.setCurrentTenantCount(property.getCurrentTenantCount() - 1);

            // Update property status if now available
            if (property.isAvailable() && property.getStatus() == PropertyStatus.OCCUPIED) {
                property.setStatus(PropertyStatus.AVAILABLE);
            }

            propertyRepository.save(property);
        }
    }

    @Transactional
    public void recalculateTenantCount(Long propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        // Count active tenants for this property
        long activeTenantCount = property.getTenants().stream()
                .filter(tenant -> tenant.getStatus() != null &&
                       (tenant.getStatus().toString().equals("ACTIVE") ||
                        tenant.getStatus().toString().equals("CURRENT")))
                .count();

        property.setCurrentTenantCount((int) activeTenantCount);

        // Update property status based on availability
        if (property.isAvailable() && property.getStatus() == PropertyStatus.OCCUPIED) {
            property.setStatus(PropertyStatus.AVAILABLE);
        } else if (!property.isAvailable() && property.getStatus() == PropertyStatus.AVAILABLE) {
            property.setStatus(PropertyStatus.OCCUPIED);
        }

        propertyRepository.save(property);
    }

    private void mapDtoToEntity(PropertyDto dto, Property property) {
        property.setPropertyName(dto.getPropertyName());
        property.setAddress(dto.getAddress());
        property.setCity(dto.getCity());
        property.setState(dto.getState());
        property.setZipCode(dto.getZipCode());
        property.setPropertyType(dto.getPropertyType());
        property.setNumberOfRooms(dto.getNumberOfRooms());
        property.setBedrooms(dto.getBedrooms());
        property.setBathrooms(dto.getBathrooms());
        property.setArea(dto.getArea());
        property.setRentAmount(dto.getRentAmount());
        property.setStatus(dto.getStatus());

        // Set description and features
        property.setDescription(dto.getDescription());
        property.setFeatures(dto.getFeatures());

        // Convert image lists to JSON strings
        try {
            if (dto.getImageUrls() != null && !dto.getImageUrls().isEmpty()) {
                property.setImageUrls(objectMapper.writeValueAsString(dto.getImageUrls()));
                // Set first image as main image
                property.setImageUrl(dto.getImageUrls().get(0));
            } else if (dto.getImageUrl() != null) {
                property.setImageUrl(dto.getImageUrl());
            }

            if (dto.getImagePublicIds() != null && !dto.getImagePublicIds().isEmpty()) {
                property.setImagePublicIds(objectMapper.writeValueAsString(dto.getImagePublicIds()));
                // Set first public ID as main
                property.setImagePublicId(dto.getImagePublicIds().get(0));
            } else if (dto.getImagePublicId() != null) {
                property.setImagePublicId(dto.getImagePublicId());
            }
        } catch (Exception e) {
            log.error("Error converting image lists to JSON", e);
        }

        // Set additional details
        property.setYearBuilt(dto.getYearBuilt());
        property.setFurnished(dto.getFurnished());
        property.setPetsAllowed(dto.getPetsAllowed());
        property.setParkingAvailable(dto.getParkingAvailable());
        property.setParkingSpots(dto.getParkingSpots());

        if (dto.getMaxTenants() != null && dto.getMaxTenants() > 0) {
            property.setMaxTenants(dto.getMaxTenants());
        } else {
            property.setMaxTenants(1);
        }
    }

    private PropertyDto mapEntityToDto(Property property) {
        PropertyDto dto = new PropertyDto();
        dto.setId(property.getId());
        dto.setPropertyName(property.getPropertyName());
        dto.setAddress(property.getAddress());
        dto.setCity(property.getCity());
        dto.setState(property.getState());
        dto.setZipCode(property.getZipCode());
        dto.setPropertyType(property.getPropertyType());
        dto.setNumberOfRooms(property.getNumberOfRooms());
        dto.setBedrooms(property.getBedrooms());
        dto.setBathrooms(property.getBathrooms());
        dto.setArea(property.getArea());
        dto.setRentAmount(property.getRentAmount());
        dto.setStatus(property.getStatus());

        // Set description and features
        dto.setDescription(property.getDescription());
        dto.setFeatures(property.getFeatures());

        // Convert JSON strings back to lists
        try {
            if (property.getImageUrls() != null && !property.getImageUrls().isEmpty()) {
                List<String> imageUrls = objectMapper.readValue(
                    property.getImageUrls(),
                    new TypeReference<List<String>>() {}
                );
                dto.setImageUrls(imageUrls);
            } else {
                dto.setImageUrls(new ArrayList<>());
            }

            if (property.getImagePublicIds() != null && !property.getImagePublicIds().isEmpty()) {
                List<String> imagePublicIds = objectMapper.readValue(
                    property.getImagePublicIds(),
                    new TypeReference<List<String>>() {}
                );
                dto.setImagePublicIds(imagePublicIds);
            } else {
                dto.setImagePublicIds(new ArrayList<>());
            }
        } catch (Exception e) {
            log.error("Error converting JSON to image lists", e);
            dto.setImageUrls(new ArrayList<>());
            dto.setImagePublicIds(new ArrayList<>());
        }

        // Set main image
        dto.setImageUrl(property.getImageUrl());
        dto.setImagePublicId(property.getImagePublicId());

        // Set additional details
        dto.setYearBuilt(property.getYearBuilt());
        dto.setFurnished(property.getFurnished());
        dto.setPetsAllowed(property.getPetsAllowed());
        dto.setParkingAvailable(property.getParkingAvailable());
        dto.setParkingSpots(property.getParkingSpots());

        dto.setMaxTenants(property.getMaxTenants());
        dto.setCurrentTenantCount(property.getCurrentTenantCount());
        dto.setAvailable(property.isAvailable());
        dto.setAvailableSlots(property.getAvailableSlots());
        return dto;
    }
}

