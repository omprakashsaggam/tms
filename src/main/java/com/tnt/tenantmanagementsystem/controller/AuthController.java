package com.tnt.tenantmanagementsystem.controller;

import com.tnt.tenantmanagementsystem.dto.JwtResponse;
import com.tnt.tenantmanagementsystem.dto.LoginRequest;
import com.tnt.tenantmanagementsystem.dto.RegisterRequest;
import com.tnt.tenantmanagementsystem.entity.User;
import com.tnt.tenantmanagementsystem.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        // Public registration is disabled
        return ResponseEntity.status(403).body("Public registration is disabled. Please contact administrator.");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        try {
            JwtResponse jwtResponse = authService.login(request);

            // Set JWT token in HttpOnly cookie
            Cookie jwtCookie = new Cookie("JWT-TOKEN", jwtResponse.getToken());
            jwtCookie.setHttpOnly(true);
            jwtCookie.setSecure(false); // Set to true in production with HTTPS
            jwtCookie.setPath("/");
            jwtCookie.setMaxAge(24 * 60 * 60); // 24 hours
            response.addCookie(jwtCookie);

            return ResponseEntity.ok(jwtResponse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid username or password");
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        // Clear the JWT cookie
        Cookie jwtCookie = new Cookie("JWT-TOKEN", null);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setSecure(false);
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(0); // Delete cookie
        response.addCookie(jwtCookie);

        return ResponseEntity.ok("Logged out successfully");
    }
}

