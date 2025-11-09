package com.tnt.tenantmanagementsystem.controller;

import com.tnt.tenantmanagementsystem.dto.MaintenanceRequestDto;
import com.tnt.tenantmanagementsystem.entity.RequestStatus;
import com.tnt.tenantmanagementsystem.service.CloudinaryService;
import com.tnt.tenantmanagementsystem.service.MaintenanceRequestService;
import com.tnt.tenantmanagementsystem.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
@RequiredArgsConstructor
public class MaintenanceRequestRestController {

    private final MaintenanceRequestService maintenanceRequestService;
    private final CloudinaryService cloudinaryService;
    private final TenantService tenantService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<MaintenanceRequestDto>> getAllMaintenanceRequests() {
        return ResponseEntity.ok(maintenanceRequestService.getAllMaintenanceRequests());
    }

    @GetMapping("/my-requests")
    public ResponseEntity<List<MaintenanceRequestDto>> getMyMaintenanceRequests(Authentication authentication) {
        try {
            var tenantDto = tenantService.getTenantByUsername(authentication.getName());
            return ResponseEntity.ok(maintenanceRequestService.getMaintenanceRequestsByTenant(tenantDto.getId()));
        } catch (Exception e) {
            return ResponseEntity.ok(List.of());
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'TENANT')")
    public ResponseEntity<MaintenanceRequestDto> getMaintenanceRequestById(@PathVariable Long id) {
        return ResponseEntity.ok(maintenanceRequestService.getMaintenanceRequestById(id));
    }

    @GetMapping("/tenant/{tenantId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'TENANT')")
    public ResponseEntity<List<MaintenanceRequestDto>> getMaintenanceRequestsByTenant(@PathVariable Long tenantId) {
        return ResponseEntity.ok(maintenanceRequestService.getMaintenanceRequestsByTenant(tenantId));
    }

    @GetMapping("/property/{propertyId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<MaintenanceRequestDto>> getMaintenanceRequestsByProperty(@PathVariable Long propertyId) {
        return ResponseEntity.ok(maintenanceRequestService.getMaintenanceRequestsByProperty(propertyId));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<MaintenanceRequestDto>> getMaintenanceRequestsByStatus(@PathVariable RequestStatus status) {
        return ResponseEntity.ok(maintenanceRequestService.getMaintenanceRequestsByStatus(status));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'TENANT')")
    public ResponseEntity<MaintenanceRequestDto> createMaintenanceRequest(@Valid @RequestBody MaintenanceRequestDto dto) {
        return ResponseEntity.ok(maintenanceRequestService.createMaintenanceRequest(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<MaintenanceRequestDto> updateMaintenanceRequest(@PathVariable Long id, @Valid @RequestBody MaintenanceRequestDto dto) {
        return ResponseEntity.ok(maintenanceRequestService.updateMaintenanceRequest(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteMaintenanceRequest(@PathVariable Long id) {
        maintenanceRequestService.deleteMaintenanceRequest(id);
        return ResponseEntity.ok("Maintenance request deleted successfully");
    }

    @PostMapping("/{id}/upload-image")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'TENANT')")
    public ResponseEntity<MaintenanceRequestDto> uploadMaintenanceImage(
            @PathVariable Long id,
            @RequestParam("image") MultipartFile image) {
        MaintenanceRequestDto request = maintenanceRequestService.getMaintenanceRequestById(id);

        // Delete old image if exists
        if (request.getImageUrl() != null) {
            cloudinaryService.deleteImage(request.getImageUrl());
        }

        // Upload new image
        String imageUrl = cloudinaryService.uploadImage(image, "maintenance");
        request.setImageUrl(imageUrl);

        return ResponseEntity.ok(maintenanceRequestService.updateMaintenanceRequest(id, request));
    }
}

