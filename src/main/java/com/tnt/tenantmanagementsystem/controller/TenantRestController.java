package com.tnt.tenantmanagementsystem.controller;

import com.tnt.tenantmanagementsystem.dto.TenantDto;
import com.tnt.tenantmanagementsystem.entity.TenantStatus;
import com.tnt.tenantmanagementsystem.service.CloudinaryService;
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
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
public class TenantRestController {

    private final TenantService tenantService;
    private final CloudinaryService cloudinaryService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<TenantDto>> getAllTenants() {
        return ResponseEntity.ok(tenantService.getAllTenants());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<TenantDto> getTenantById(@PathVariable Long id) {
        return ResponseEntity.ok(tenantService.getTenantById(id));
    }

    @GetMapping("/me")
    public ResponseEntity<TenantDto> getCurrentTenant(Authentication authentication) {
        String username = authentication.getName();
        return ResponseEntity.ok(tenantService.getTenantByUsername(username));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<TenantDto>> getTenantsByStatus(@PathVariable TenantStatus status) {
        return ResponseEntity.ok(tenantService.getTenantsByStatus(status));
    }

    @GetMapping("/property/{propertyId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<TenantDto>> getTenantsByProperty(@PathVariable Long propertyId) {
        return ResponseEntity.ok(tenantService.getTenantsByProperty(propertyId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<TenantDto> createTenant(@Valid @RequestBody TenantDto dto) {
        return ResponseEntity.ok(tenantService.createTenant(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<TenantDto> updateTenant(@PathVariable Long id, @Valid @RequestBody TenantDto dto) {
        return ResponseEntity.ok(tenantService.updateTenant(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteTenant(@PathVariable Long id) {
        tenantService.deleteTenant(id);
        return ResponseEntity.ok("Tenant deleted successfully");
    }

    @PostMapping("/{id}/upload-profile-image")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<TenantDto> uploadProfileImage(
            @PathVariable Long id,
            @RequestParam("image") MultipartFile image) {
        TenantDto tenant = tenantService.getTenantById(id);

        // Delete old image if exists
        if (tenant.getProfileImageUrl() != null) {
            cloudinaryService.deleteImage(tenant.getProfileImageUrl());
        }

        // Upload new image
        String imageUrl = cloudinaryService.uploadImage(image, "tenants/profiles");
        tenant.setProfileImageUrl(imageUrl);

        return ResponseEntity.ok(tenantService.updateTenant(id, tenant));
    }

    @PostMapping("/{id}/upload-idproof")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<TenantDto> uploadIdProof(
            @PathVariable Long id,
            @RequestParam("image") MultipartFile image) {
        TenantDto tenant = tenantService.getTenantById(id);

        // Delete old image if exists
        if (tenant.getIdProofImageUrl() != null) {
            cloudinaryService.deleteImage(tenant.getIdProofImageUrl());
        }

        // Upload new image
        String imageUrl = cloudinaryService.uploadImage(image, "tenants/idproofs");
        tenant.setIdProofImageUrl(imageUrl);

        return ResponseEntity.ok(tenantService.updateTenant(id, tenant));
    }
}

