package com.tnt.tenantmanagementsystem.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }


    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            // Check if user has ADMIN or MANAGER role
            boolean isAdmin = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch(role -> role.equals("ROLE_ADMIN") || role.equals("ROLE_MANAGER"));

            if (isAdmin) {
                return "admin-dashboard";
            } else {
                return "tenant-dashboard";
            }
        }
        return "redirect:/login";
    }

    @GetMapping("/settings")
    public String settings(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            // Check if user has ADMIN or MANAGER role
            boolean isAdmin = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch(role -> role.equals("ROLE_ADMIN") || role.equals("ROLE_MANAGER"));

            if (isAdmin) {
                return "admin-settings";
            } else {
                return "tenant-settings";
            }
        }
        return "redirect:/login";
    }

    @GetMapping("/inquiries")
    public String inquiries(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            // Check if user has ADMIN or MANAGER role
            boolean isAdmin = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch(role -> role.equals("ROLE_ADMIN") || role.equals("ROLE_MANAGER"));

            if (isAdmin) {
                return "inquiries/list";
            } else {
                return "redirect:/dashboard";
            }
        }
        return "redirect:/login";
    }

    @GetMapping("/test-inquiry")
    public String testInquiry() {
        return "test-inquiry";
    }

    @GetMapping("/reports")
    public String reports(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            // Check if user has ADMIN or MANAGER role
            boolean isAdmin = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch(role -> role.equals("ROLE_ADMIN") || role.equals("ROLE_MANAGER"));

            if (isAdmin) {
                return "reports";
            } else {
                return "redirect:/dashboard";
            }
        }
        return "redirect:/login";
    }
}

