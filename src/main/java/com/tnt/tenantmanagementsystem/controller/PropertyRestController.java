package com.tnt.tenantmanagementsystem.controller;

import com.tnt.tenantmanagementsystem.dto.PropertyDto;
import com.tnt.tenantmanagementsystem.entity.PropertyStatus;
import com.tnt.tenantmanagementsystem.service.CloudinaryService;
import com.tnt.tenantmanagementsystem.service.PropertyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/properties")
@RequiredArgsConstructor
public class PropertyRestController {

    private final PropertyService propertyService;
    private final CloudinaryService cloudinaryService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<PropertyDto>> getAllProperties() {
        return ResponseEntity.ok(propertyService.getAllProperties());
    }

    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<PropertyDto>> getAvailableProperties() {
        List<PropertyDto> allProperties = propertyService.getAllProperties();
        List<PropertyDto> availableProperties = allProperties.stream()
                .filter(PropertyDto::getAvailable)
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(availableProperties);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PropertyDto> getPropertyById(@PathVariable Long id) {
        return ResponseEntity.ok(propertyService.getPropertyById(id));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<PropertyDto>> getPropertiesByStatus(@PathVariable PropertyStatus status) {
        return ResponseEntity.ok(propertyService.getPropertiesByStatus(status));
    }

    @GetMapping("/city/{city}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<PropertyDto>> getPropertiesByCity(@PathVariable String city) {
        return ResponseEntity.ok(propertyService.getPropertiesByCity(city));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PropertyDto> createProperty(@Valid @RequestBody PropertyDto dto) {
        return ResponseEntity.ok(propertyService.createProperty(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PropertyDto> updateProperty(@PathVariable Long id, @Valid @RequestBody PropertyDto dto) {
        return ResponseEntity.ok(propertyService.updateProperty(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteProperty(@PathVariable Long id) {
        propertyService.deleteProperty(id);
        return ResponseEntity.ok("Property deleted successfully");
    }

    @PostMapping("/{id}/upload-image")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PropertyDto> uploadPropertyImage(
            @PathVariable Long id,
            @RequestParam("image") MultipartFile image) {
        PropertyDto property = propertyService.getPropertyById(id);

        // Delete old image if exists
        if (property.getImageUrl() != null) {
            cloudinaryService.deleteImage(property.getImageUrl());
        }

        // Upload new image
        String imageUrl = cloudinaryService.uploadImage(image, "properties");
        property.setImageUrl(imageUrl);

        return ResponseEntity.ok(propertyService.updateProperty(id, property));
    }

    @PostMapping("/{id}/upload-images")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PropertyDto> uploadPropertyImages(
            @PathVariable Long id,
            @RequestParam("images") MultipartFile[] images) {
        PropertyDto property = propertyService.getPropertyById(id);

        List<String> imageUrls = new java.util.ArrayList<>();
        List<String> imagePublicIds = new java.util.ArrayList<>();

        // Upload all images
        for (MultipartFile image : images) {
            if (!image.isEmpty()) {
                String imageUrl = cloudinaryService.uploadImage(image, "properties");
                imageUrls.add(imageUrl);

                // Extract public ID from URL (simplified - adjust based on Cloudinary URL structure)
                String publicId = extractPublicIdFromUrl(imageUrl);
                imagePublicIds.add(publicId);
            }
        }

        // Update property with new images
        property.setImageUrls(imageUrls);
        property.setImagePublicIds(imagePublicIds);

        return ResponseEntity.ok(propertyService.updateProperty(id, property));
    }

    @DeleteMapping("/{id}/image/{index}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PropertyDto> deletePropertyImage(
            @PathVariable Long id,
            @PathVariable int index) {
        PropertyDto property = propertyService.getPropertyById(id);

        if (property.getImageUrls() != null && index < property.getImageUrls().size()) {
            // Delete from Cloudinary
            String imageUrl = property.getImageUrls().get(index);
            cloudinaryService.deleteImage(imageUrl);

            // Remove from lists
            property.getImageUrls().remove(index);
            if (property.getImagePublicIds() != null && index < property.getImagePublicIds().size()) {
                property.getImagePublicIds().remove(index);
            }

            return ResponseEntity.ok(propertyService.updateProperty(id, property));
        }

        return ResponseEntity.badRequest().build();
    }

    private String extractPublicIdFromUrl(String url) {
        // Extract public ID from Cloudinary URL
        // Example: https://res.cloudinary.com/cloud/image/upload/v123/properties/abc123.jpg
        // Public ID: properties/abc123
        try {
            String[] parts = url.split("/upload/");
            if (parts.length > 1) {
                String pathAfterUpload = parts[1];
                String[] segments = pathAfterUpload.split("/");
                if (segments.length > 2) {
                    return segments[1] + "/" + segments[2].split("\\.")[0];
                }
            }
        } catch (Exception e) {
            // Return URL as fallback
        }
        return url;
    }
}

