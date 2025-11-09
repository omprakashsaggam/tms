package com.tnt.tenantmanagementsystem.service;

import com.tnt.tenantmanagementsystem.dto.TenantDto;
import com.tnt.tenantmanagementsystem.entity.Property;
import com.tnt.tenantmanagementsystem.entity.Role;
import com.tnt.tenantmanagementsystem.entity.Tenant;
import com.tnt.tenantmanagementsystem.entity.TenantStatus;
import com.tnt.tenantmanagementsystem.entity.User;
import com.tnt.tenantmanagementsystem.repository.PropertyRepository;
import com.tnt.tenantmanagementsystem.repository.TenantRepository;
import com.tnt.tenantmanagementsystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TenantService {

    private final TenantRepository tenantRepository;
    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%";
    private static final SecureRandom RANDOM = new SecureRandom();

    @Transactional
    public TenantDto createTenant(TenantDto dto) {
        // Check if email already exists
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // Generate username from email (before @ symbol)
        String username = dto.getEmail().split("@")[0];

        // If username exists, append random number
        if (userRepository.existsByUsername(username)) {
            username = username + RANDOM.nextInt(1000);
        }

        // Generate random password
        String temporaryPassword = generateRandomPassword(12);

        // Create user account
        Set<Role> roles = new HashSet<>();
        roles.add(Role.ROLE_TENANT);

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(temporaryPassword))
                .email(dto.getEmail())
                .fullName(dto.getFirstName() + " " + dto.getLastName())
                .phoneNumber(dto.getPhoneNumber())
                .roles(roles)
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);
        log.info("User account created for tenant: {}", username);

        // Create tenant record
        Tenant tenant = new Tenant();
        mapDtoToEntity(dto, tenant);
        tenant.setUser(savedUser);

        if (dto.getPropertyId() != null) {
            Property property = propertyRepository.findById(dto.getPropertyId())
                    .orElseThrow(() -> new RuntimeException("Property not found"));

            // Check if property has available capacity
            if (property.getCurrentTenantCount() >= property.getMaxTenants()) {
                throw new RuntimeException("Property is at full capacity. Cannot assign more tenants.");
            }

            tenant.setProperty(property);

            // Increment tenant count for the property
            property.setCurrentTenantCount(property.getCurrentTenantCount() + 1);
            if (!property.isAvailable()) {
                property.setStatus(com.tnt.tenantmanagementsystem.entity.PropertyStatus.OCCUPIED);
            }
            propertyRepository.save(property);

            // Send property assignment email
            try {
                emailService.sendPropertyAssignmentEmail(
                    dto.getEmail(),
                    dto.getFirstName() + " " + dto.getLastName(),
                    property.getPropertyName(),
                    property.getAddress()
                );
            } catch (Exception e) {
                log.error("Failed to send property assignment email", e);
            }
        }

        Tenant savedTenant = tenantRepository.save(tenant);
        log.info("Tenant created successfully: {}", savedTenant.getId());

        // Send welcome email with credentials
        try {
            emailService.sendTenantWelcomeEmail(
                dto.getEmail(),
                dto.getFirstName() + " " + dto.getLastName(),
                username,
                temporaryPassword
            );
            log.info("Welcome email sent to: {}", dto.getEmail());
        } catch (Exception e) {
            log.error("Failed to send welcome email to: {}", dto.getEmail(), e);
        }

        // Notify admin about new tenant
        try {
            // Get admin email - you can modify this to get actual admin email
            emailService.sendTenantCreatedNotification(
                "OmprakashreddySaggam@gmail.com",
                dto.getFirstName() + " " + dto.getLastName(),
                dto.getEmail()
            );
        } catch (Exception e) {
            log.error("Failed to send admin notification", e);
        }

        return mapEntityToDto(savedTenant);
    }

    private String generateRandomPassword(int length) {
        StringBuilder password = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            password.append(CHARACTERS.charAt(RANDOM.nextInt(CHARACTERS.length())));
        }
        return password.toString();
    }

    @Transactional
    public TenantDto updateTenant(Long id, TenantDto dto) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        Long oldPropertyId = tenant.getProperty() != null ? tenant.getProperty().getId() : null;

        mapDtoToEntity(dto, tenant);

        if (dto.getPropertyId() != null) {
            Property newProperty = propertyRepository.findById(dto.getPropertyId())
                    .orElseThrow(() -> new RuntimeException("Property not found"));

            // If property changed, update tenant counts
            if (oldPropertyId == null || !oldPropertyId.equals(dto.getPropertyId())) {

                // Check if new property has available capacity
                if (newProperty.getCurrentTenantCount() >= newProperty.getMaxTenants()) {
                    throw new RuntimeException("Property is at full capacity. Cannot assign more tenants.");
                }

                // Decrement count from old property
                if (oldPropertyId != null) {
                    Property oldProperty = propertyRepository.findById(oldPropertyId).orElse(null);
                    if (oldProperty != null && oldProperty.getCurrentTenantCount() > 0) {
                        oldProperty.setCurrentTenantCount(oldProperty.getCurrentTenantCount() - 1);
                        if (oldProperty.isAvailable() && oldProperty.getStatus() == com.tnt.tenantmanagementsystem.entity.PropertyStatus.OCCUPIED) {
                            oldProperty.setStatus(com.tnt.tenantmanagementsystem.entity.PropertyStatus.AVAILABLE);
                        }
                        propertyRepository.save(oldProperty);
                    }
                }

                // Increment count for new property
                newProperty.setCurrentTenantCount(newProperty.getCurrentTenantCount() + 1);
                if (!newProperty.isAvailable()) {
                    newProperty.setStatus(com.tnt.tenantmanagementsystem.entity.PropertyStatus.OCCUPIED);
                }
                propertyRepository.save(newProperty);

                tenant.setProperty(newProperty);

                try {
                    emailService.sendPropertyAssignmentEmail(
                        tenant.getEmail(),
                        tenant.getFirstName() + " " + tenant.getLastName(),
                        newProperty.getPropertyName(),
                        newProperty.getAddress()
                    );
                } catch (Exception e) {
                    log.error("Failed to send property assignment email", e);
                }
            }
        } else if (oldPropertyId != null) {
            // Property was removed, decrement old property count
            Property oldProperty = propertyRepository.findById(oldPropertyId).orElse(null);
            if (oldProperty != null && oldProperty.getCurrentTenantCount() > 0) {
                oldProperty.setCurrentTenantCount(oldProperty.getCurrentTenantCount() - 1);
                if (oldProperty.isAvailable() && oldProperty.getStatus() == com.tnt.tenantmanagementsystem.entity.PropertyStatus.OCCUPIED) {
                    oldProperty.setStatus(com.tnt.tenantmanagementsystem.entity.PropertyStatus.AVAILABLE);
                }
                propertyRepository.save(oldProperty);
            }
            tenant.setProperty(null);
        }

        Tenant updatedTenant = tenantRepository.save(tenant);
        return mapEntityToDto(updatedTenant);
    }

    public TenantDto getTenantById(Long id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));
        return mapEntityToDto(tenant);
    }

    public TenantDto getTenantByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Tenant tenant = tenantRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Tenant not found for user"));

        return mapEntityToDto(tenant);
    }

    public List<TenantDto> getAllTenants() {
        return tenantRepository.findAll().stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    public List<TenantDto> getTenantsByStatus(TenantStatus status) {
        return tenantRepository.findByStatus(status).stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    public List<TenantDto> getTenantsByProperty(Long propertyId) {
        return tenantRepository.findByPropertyId(propertyId).stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteTenant(Long id) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        // Decrement property tenant count if tenant was assigned to a property
        if (tenant.getProperty() != null) {
            Property property = tenant.getProperty();
            if (property.getCurrentTenantCount() > 0) {
                property.setCurrentTenantCount(property.getCurrentTenantCount() - 1);
                if (property.isAvailable() && property.getStatus() == com.tnt.tenantmanagementsystem.entity.PropertyStatus.OCCUPIED) {
                    property.setStatus(com.tnt.tenantmanagementsystem.entity.PropertyStatus.AVAILABLE);
                }
                propertyRepository.save(property);
            }
        }

        tenantRepository.deleteById(id);
    }

    private void mapDtoToEntity(TenantDto dto, Tenant tenant) {
        tenant.setFirstName(dto.getFirstName());
        tenant.setLastName(dto.getLastName());
        tenant.setEmail(dto.getEmail());
        tenant.setPhoneNumber(dto.getPhoneNumber());
        tenant.setIdProof(dto.getIdProof());
        tenant.setMoveInDate(dto.getMoveInDate());
        tenant.setMoveOutDate(dto.getMoveOutDate());
        tenant.setStatus(dto.getStatus());
        tenant.setDepositAmount(dto.getDepositAmount());
        tenant.setMonthlyRent(dto.getMonthlyRent());
        tenant.setProfileImageUrl(dto.getProfileImageUrl());
        tenant.setIdProofImageUrl(dto.getIdProofImageUrl());
    }

    private TenantDto mapEntityToDto(Tenant tenant) {
        TenantDto dto = new TenantDto();
        dto.setId(tenant.getId());
        dto.setFirstName(tenant.getFirstName());
        dto.setLastName(tenant.getLastName());
        dto.setEmail(tenant.getEmail());
        dto.setPhoneNumber(tenant.getPhoneNumber());
        dto.setIdProof(tenant.getIdProof());
        dto.setMoveInDate(tenant.getMoveInDate());
        dto.setMoveOutDate(tenant.getMoveOutDate());
        dto.setStatus(tenant.getStatus());
        dto.setEnabled(tenant.getStatus() == TenantStatus.ACTIVE); // Set enabled based on status
        dto.setDepositAmount(tenant.getDepositAmount());
        dto.setMonthlyRent(tenant.getMonthlyRent());
        dto.setProfileImageUrl(tenant.getProfileImageUrl());
        dto.setIdProofImageUrl(tenant.getIdProofImageUrl());

        if (tenant.getProperty() != null) {
            dto.setPropertyId(tenant.getProperty().getId());
            dto.setPropertyName(tenant.getProperty().getPropertyName());
        }

        return dto;
    }
}

