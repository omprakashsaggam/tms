package com.tnt.tenantmanagementsystem.controller;

import com.tnt.tenantmanagementsystem.dto.UserProfileDto;
import com.tnt.tenantmanagementsystem.service.CloudinaryService;
import com.tnt.tenantmanagementsystem.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@Slf4j
public class UserProfileController {

    private final UserProfileService userProfileService;
    private final CloudinaryService cloudinaryService;

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        UserProfileDto profile = userProfileService.getUserProfile(username);

        Map<String, Object> response = new HashMap<>();
        response.put("username", profile.getUsername());
        response.put("fullName", profile.getFullName());
        response.put("email", profile.getEmail());

        // Get roles from authentication
        List<String> roles = authentication.getAuthorities().stream()
                .map(auth -> auth.getAuthority())
                .collect(java.util.stream.Collectors.toList());
        response.put("roles", roles);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<UserProfileDto> getProfile(Authentication authentication) {
        String username = authentication.getName();
        UserProfileDto profile = userProfileService.getUserProfile(username);
        return ResponseEntity.ok(profile);
    }

    @PutMapping
    public ResponseEntity<?> updateProfile(
            @RequestBody UserProfileDto dto,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            log.info("Updating profile for user: {}", username);

            UserProfileDto updatedProfile = userProfileService.updateProfile(username, dto);
            return ResponseEntity.ok(updatedProfile);
        } catch (RuntimeException e) {
            log.error("Error updating profile: {}", e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            log.error("Unexpected error updating profile: {}", e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "An unexpected error occurred: " + e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @PostMapping("/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @RequestBody Map<String, String> passwordData,
            Authentication authentication) {
        try {
            String username = authentication.getName();
            String currentPassword = passwordData.get("currentPassword");
            String newPassword = passwordData.get("newPassword");
            String confirmPassword = passwordData.get("confirmPassword");

            if (!newPassword.equals(confirmPassword)) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "New passwords do not match");
                return ResponseEntity.badRequest().body(error);
            }

            userProfileService.changePassword(username, currentPassword, newPassword);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Password changed successfully");
            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/upload-image")
    public ResponseEntity<Map<String, String>> uploadProfileImage(
            @RequestParam("image") MultipartFile image,
            Authentication authentication) {
        try {
            String username = authentication.getName();

            // Upload image to Cloudinary
            String imageUrl = cloudinaryService.uploadImage(image, "profiles");

            // Update user profile
            userProfileService.updateProfileImage(username, imageUrl);

            Map<String, String> response = new HashMap<>();
            response.put("imageUrl", imageUrl);
            response.put("message", "Profile image uploaded successfully");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error uploading profile image: {}", e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to upload image: " + e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}

