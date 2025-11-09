package com.tnt.tenantmanagementsystem.config;

import com.tnt.tenantmanagementsystem.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints - must be first
                        .requestMatchers("/", "/login", "/error", "/test-inquiry", "/api/auth/login", "/api/auth/logout",
                                        "/api/public/**", "/css/**", "/js/**", "/images/**", "/static/**").permitAll()

                        // Admin-only endpoints
                        .requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")

                        // Manager and Admin endpoints
                        .requestMatchers("/manager/**", "/api/manager/**").hasAnyRole("ADMIN", "MANAGER")

                        // Tenant-specific routes
                        .requestMatchers("/tenant/**").hasRole("TENANT")

                        // Page routes - require authentication
                        .requestMatchers("/dashboard", "/tenants", "/tenants/**", "/properties", "/properties/**",
                                        "/payments", "/payments/**", "/maintenance", "/maintenance/**",
                                        "/inquiries", "/inquiries/**", "/reports", "/settings").authenticated()

                        // API routes - require authentication (except /api/public which is already allowed above)
                        .requestMatchers("/api/**").authenticated()

                        // All other requests require authentication
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) -> {
                            String requestURI = request.getRequestURI();

                            // Debug logging
                            System.out.println("=== AUTHENTICATION FAILED ===");
                            System.out.println("Request URI: " + requestURI);
                            System.out.println("Has cookies: " + (request.getCookies() != null));
                            if (request.getCookies() != null) {
                                for (jakarta.servlet.http.Cookie cookie : request.getCookies()) {
                                    System.out.println("Cookie: " + cookie.getName() + " = " + (cookie.getValue() != null ? "[PRESENT]" : "[NULL]"));
                                }
                            }
                            System.out.println("Auth header: " + request.getHeader("Authorization"));
                            System.out.println("Exception: " + authException.getMessage());
                            System.out.println("=============================");

                            // If it's an API request, return 401
                            if (requestURI.startsWith("/api/")) {
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
                            } else {
                                // For page requests, redirect to login
                                response.sendRedirect("/login?redirect=" + requestURI);
                            }
                        })
                );

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

