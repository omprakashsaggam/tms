package com.tnt.tenantmanagementsystem.controller;

import com.tnt.tenantmanagementsystem.service.MaintenanceRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/maintenance")
@RequiredArgsConstructor
public class MaintenanceController {

    private final MaintenanceRequestService maintenanceRequestService;

    @GetMapping
    public String listMaintenanceRequests(Model model) {
        // Don't load data here - let DataTables handle it via AJAX /api/maintenance
        return "maintenance/list";
    }

    @GetMapping("/create")
    public String createMaintenanceRequestForm() {
        return "maintenance/create";
    }

    @GetMapping("/{id}")
    public String viewMaintenanceRequest(@PathVariable Long id, Model model) {
        model.addAttribute("request", maintenanceRequestService.getMaintenanceRequestById(id));
        return "maintenance/view";
    }
}

