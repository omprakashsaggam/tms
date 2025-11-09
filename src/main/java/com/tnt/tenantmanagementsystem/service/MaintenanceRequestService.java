package com.tnt.tenantmanagementsystem.service;

import com.tnt.tenantmanagementsystem.dto.MaintenanceRequestDto;
import com.tnt.tenantmanagementsystem.entity.MaintenanceRequest;
import com.tnt.tenantmanagementsystem.entity.Property;
import com.tnt.tenantmanagementsystem.entity.RequestStatus;
import com.tnt.tenantmanagementsystem.entity.Tenant;
import com.tnt.tenantmanagementsystem.repository.MaintenanceRequestRepository;
import com.tnt.tenantmanagementsystem.repository.PropertyRepository;
import com.tnt.tenantmanagementsystem.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MaintenanceRequestService {

    private final MaintenanceRequestRepository maintenanceRequestRepository;
    private final TenantRepository tenantRepository;
    private final PropertyRepository propertyRepository;
    private final EmailService emailService;

    @Transactional
    public MaintenanceRequestDto createMaintenanceRequest(MaintenanceRequestDto dto) {
        Tenant tenant = tenantRepository.findById(dto.getTenantId())
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        Property property = propertyRepository.findById(dto.getPropertyId())
                .orElseThrow(() -> new RuntimeException("Property not found"));

        MaintenanceRequest request = MaintenanceRequest.builder()
                .tenant(tenant)
                .property(property)
                .title(dto.getTitle())
                .description(dto.getDescription())
                .priority(dto.getPriority())
                .status(dto.getStatus() != null ? dto.getStatus() : RequestStatus.OPEN)
                .imageUrl(dto.getImageUrl())
                .imagePublicId(dto.getImagePublicId())
                .build();

        MaintenanceRequest savedRequest = maintenanceRequestRepository.save(request);

        // Send email notification to admin
        try {
            emailService.sendMaintenanceRequestNotification(
                "OmprakashreddySaggam@gmail.com",
                tenant.getFirstName() + " " + tenant.getLastName(),
                dto.getDescription(),
                dto.getPriority().toString()
            );
            log.info("Maintenance request notification sent to admin");
        } catch (Exception e) {
            log.error("Failed to send maintenance request notification", e);
        }

        return mapEntityToDto(savedRequest);
    }

    @Transactional
    public MaintenanceRequestDto updateMaintenanceRequest(Long id, MaintenanceRequestDto dto) {
        MaintenanceRequest request = maintenanceRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Maintenance request not found"));

        RequestStatus oldStatus = request.getStatus();

        request.setTitle(dto.getTitle());
        request.setDescription(dto.getDescription());
        request.setPriority(dto.getPriority());
        request.setStatus(dto.getStatus());
        request.setImageUrl(dto.getImageUrl());
        request.setImagePublicId(dto.getImagePublicId());

        if (dto.getStatus() == RequestStatus.RESOLVED || dto.getStatus() == RequestStatus.CLOSED) {
            request.setResolvedAt(LocalDateTime.now());
        }

        MaintenanceRequest updatedRequest = maintenanceRequestRepository.save(request);

        // Send email notification if status changed
        if (oldStatus != dto.getStatus()) {
            try {
                Tenant tenant = request.getTenant();
                emailService.sendMaintenanceStatusUpdateEmail(
                    tenant.getEmail(),
                    tenant.getFirstName() + " " + tenant.getLastName(),
                    request.getDescription(),
                    oldStatus.toString(),
                    dto.getStatus().toString()
                );
                log.info("Maintenance status update email sent to tenant: {}", tenant.getEmail());
            } catch (Exception e) {
                log.error("Failed to send maintenance status update email", e);
            }
        }

        return mapEntityToDto(updatedRequest);
    }

    public MaintenanceRequestDto getMaintenanceRequestById(Long id) {
        MaintenanceRequest request = maintenanceRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Maintenance request not found"));
        return mapEntityToDto(request);
    }

    public List<MaintenanceRequestDto> getAllMaintenanceRequests() {
        return maintenanceRequestRepository.findAll().stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    public List<MaintenanceRequestDto> getMaintenanceRequestsByTenant(Long tenantId) {
        return maintenanceRequestRepository.findByTenantId(tenantId).stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    public List<MaintenanceRequestDto> getMaintenanceRequestsByProperty(Long propertyId) {
        return maintenanceRequestRepository.findByPropertyId(propertyId).stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    public List<MaintenanceRequestDto> getMaintenanceRequestsByStatus(RequestStatus status) {
        return maintenanceRequestRepository.findByStatus(status).stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteMaintenanceRequest(Long id) {
        if (!maintenanceRequestRepository.existsById(id)) {
            throw new RuntimeException("Maintenance request not found");
        }
        maintenanceRequestRepository.deleteById(id);
    }

    private MaintenanceRequestDto mapEntityToDto(MaintenanceRequest request) {
        MaintenanceRequestDto dto = new MaintenanceRequestDto();
        dto.setId(request.getId());
        dto.setTenantId(request.getTenant().getId());
        dto.setPropertyId(request.getProperty().getId());
        dto.setTenantName(request.getTenant().getFirstName() + " " + request.getTenant().getLastName());
        dto.setPropertyName(request.getProperty().getPropertyName());
        dto.setTitle(request.getTitle());
        dto.setDescription(request.getDescription());
        dto.setPriority(request.getPriority());
        dto.setStatus(request.getStatus());
        dto.setResolvedAt(request.getResolvedAt());
        dto.setCreatedAt(request.getCreatedAt());
        dto.setImageUrl(request.getImageUrl());
        dto.setImagePublicId(request.getImagePublicId());
        return dto;
    }
}

