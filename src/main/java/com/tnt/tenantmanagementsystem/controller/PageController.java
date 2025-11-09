package com.tnt.tenantmanagementsystem.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Controller for handling page navigation
 *
 * NOTE: This controller is DISABLED because all routes are already handled by:
 * - TenantController (handles /tenants, /tenants/create, /tenants/{id}, etc.)
 * - PropertyController (handles /properties, /properties/create, /properties/{id}, etc.)
 * - PaymentController (handles /payments, /payments/create, /payments/{id}, etc.)
 * - MaintenanceController (handles /maintenance, /maintenance/create, /maintenance/{id}, etc.)
 */
// @Controller - DISABLED TO PREVENT DUPLICATE MAPPINGS
public class PageController {
    // This class is intentionally disabled
    // All page routes are handled by their respective dedicated controllers
}

