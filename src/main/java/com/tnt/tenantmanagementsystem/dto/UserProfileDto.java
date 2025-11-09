package com.tnt.tenantmanagementsystem.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.regex.Pattern;

@Data
public class UserProfileDto {
    private Long id;

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Full name is required")
    private String fullName;

    // Optional phone number - only validate if provided
    private String phoneNumber;

    // French address fields - all optional
    private String address;
    private String city;
    private String postalCode;
    private String department;
    private String region;
    private String country;

    // Profile settings - optional with defaults
    private String language;

    private String timezone;
    private String dateFormat;

    // Notification preferences
    private boolean emailNotifications;
    private boolean smsNotifications;

    // Profile image
    private String profileImageUrl;

    // Password change (optional)
    private String currentPassword;

    @Size(min = 8, message = "Password must be at least 8 characters")
    private String newPassword;

    private String confirmPassword;
}

