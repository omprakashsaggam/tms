package com.tnt.tenantmanagementsystem.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String jwt = null;
        String username = null;

        System.out.println("=== JWT FILTER ===");
        System.out.println("Request URI: " + request.getRequestURI());

        // Try to get token from Authorization header
        final String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            System.out.println("JWT found in Authorization header");
        } else if (request.getCookies() != null) {
            // Try to get token from cookie
            System.out.println("Checking cookies for JWT-TOKEN...");
            for (Cookie cookie : request.getCookies()) {
                System.out.println("Cookie found: " + cookie.getName() + " = " + (cookie.getValue() != null && !cookie.getValue().isEmpty() ? "[PRESENT]" : "[NULL/EMPTY]"));
                if ("JWT-TOKEN".equals(cookie.getName())) {
                    jwt = cookie.getValue();
                    System.out.println("JWT-TOKEN cookie value extracted!");
                    break;
                }
            }
        } else {
            System.out.println("No cookies found in request");
        }

        if (jwt != null && !jwt.isEmpty()) {
            try {
                username = jwtUtil.extractUsername(jwt);
                System.out.println("Extracted username from JWT: " + username);
            } catch (Exception e) {
                System.out.println("Cannot extract username from JWT: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.out.println("No JWT token found in request");
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (jwtUtil.validateToken(jwt, userDetails)) {
                UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
                System.out.println("✓ Authentication successful for user: " + username);
            } else {
                System.out.println("✗ JWT token validation failed for user: " + username);
            }
        } else if (username != null) {
            System.out.println("User already authenticated: " + username);
        }

        System.out.println("==================");

        filterChain.doFilter(request, response);
    }
}

