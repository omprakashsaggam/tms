package com.tnt.tenantmanagementsystem.service;

import com.tnt.tenantmanagementsystem.dto.UserProfileDto;
import com.tnt.tenantmanagementsystem.entity.User;
import com.tnt.tenantmanagementsystem.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserProfileService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserProfileDto getUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return mapToDto(user);
    }

    @Transactional
    public UserProfileDto updateProfile(String username, UserProfileDto dto) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        try {
            // Update basic info - required fields
            if (dto.getFullName() != null && !dto.getFullName().trim().isEmpty()) {
                user.setFullName(dto.getFullName());
            }
            if (dto.getEmail() != null && !dto.getEmail().trim().isEmpty()) {
                user.setEmail(dto.getEmail());
            }

            // Update optional fields
            user.setPhoneNumber(dto.getPhoneNumber());
            user.setAddress(dto.getAddress());
            user.setCity(dto.getCity());
            user.setPostalCode(dto.getPostalCode());
            user.setDepartment(dto.getDepartment());
            user.setRegion(dto.getRegion());
            user.setCountry(dto.getCountry() != null && !dto.getCountry().isEmpty() ? dto.getCountry() : "France");

            // Update settings with defaults
            user.setLanguage(dto.getLanguage() != null && !dto.getLanguage().isEmpty() ? dto.getLanguage() : "fr");
            user.setTimezone(dto.getTimezone() != null && !dto.getTimezone().isEmpty() ? dto.getTimezone() : "Europe/Paris");
            user.setDateFormat(dto.getDateFormat() != null && !dto.getDateFormat().isEmpty() ? dto.getDateFormat() : "dd/MM/yyyy");

            // Update notification preferences
            user.setEmailNotifications(dto.isEmailNotifications());
            user.setSmsNotifications(dto.isSmsNotifications());

            // Update profile image if provided
            if (dto.getProfileImageUrl() != null && !dto.getProfileImageUrl().isEmpty()) {
                user.setProfileImageUrl(dto.getProfileImageUrl());
            }

            User updatedUser = userRepository.save(user);
            log.info("Profile updated successfully for user: {}", username);

            return mapToDto(updatedUser);
        } catch (Exception e) {
            log.error("Error updating profile for user {}: {}", username, e.getMessage(), e);
            throw new RuntimeException("Failed to update profile: " + e.getMessage());
        }
    }

    @Transactional
    public void changePassword(String username, String currentPassword, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Verify current password
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }

        // Validate new password strength
        if (newPassword.length() < 8) {
            throw new RuntimeException("New password must be at least 8 characters");
        }

        // Update password
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        log.info("Password changed for user: {}", username);
    }

    @Transactional
    public void updateProfileImage(String username, String imageUrl) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setProfileImageUrl(imageUrl);
        userRepository.save(user);

        log.info("Profile image updated for user: {}", username);
    }

    private UserProfileDto mapToDto(User user) {
        UserProfileDto dto = new UserProfileDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setAddress(user.getAddress());
        dto.setCity(user.getCity());
        dto.setPostalCode(user.getPostalCode());
        dto.setDepartment(user.getDepartment());
        dto.setRegion(user.getRegion());
        dto.setCountry(user.getCountry());
        dto.setLanguage(user.getLanguage());
        dto.setTimezone(user.getTimezone());
        dto.setDateFormat(user.getDateFormat());
        dto.setEmailNotifications(user.isEmailNotifications());
        dto.setSmsNotifications(user.isSmsNotifications());
        dto.setProfileImageUrl(user.getProfileImageUrl());
        return dto;
    }
}

