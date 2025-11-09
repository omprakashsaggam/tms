package com.tnt.tenantmanagementsystem.controller;

import com.tnt.tenantmanagementsystem.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    @GetMapping
    public String listTenants(Model model) {
        // Don't load data here - let DataTables handle it via AJAX /api/tenants
        return "tenants/list";
    }

    @GetMapping("/create")
    public String createTenantForm() {
        return "tenants/create";
    }

    @GetMapping("/{id}")
    public String viewTenant(@PathVariable Long id, Model model) {
        model.addAttribute("tenant", tenantService.getTenantById(id));
        return "tenants/view";
    }

    @GetMapping("/{id}/edit")
    public String editTenantForm(@PathVariable Long id, Model model) {
        model.addAttribute("tenant", tenantService.getTenantById(id));
        return "tenants/edit";
    }

    @GetMapping("/edit/{id}")
    public String editTenantFormAlt(@PathVariable Long id, Model model) {
        model.addAttribute("tenant", tenantService.getTenantById(id));
        return "tenants/edit";
    }

    @GetMapping("/view/{id}")
    public String viewTenantAlt(@PathVariable Long id, Model model) {
        model.addAttribute("tenant", tenantService.getTenantById(id));
        return "tenants/view";
    }
}

