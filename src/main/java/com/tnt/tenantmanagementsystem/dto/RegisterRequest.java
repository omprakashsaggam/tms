package com.tnt.tenantmanagementsystem.dto;

import com.tnt.tenantmanagementsystem.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.util.Set;

@Data
public class RegisterRequest {
    @NotBlank
    private String username;

    @NotBlank
    private String password;

    @Email
    @NotBlank
    private String email;

    private String fullName;
    private String phoneNumber;
    private Set<Role> roles;
}

