package com.tnt.tenantmanagementsystem.controller;

import com.tnt.tenantmanagementsystem.service.PropertyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/properties")
@RequiredArgsConstructor
public class PropertyController {

    private final PropertyService propertyService;

    @GetMapping
    public String listProperties(Model model) {
        // Don't load data here - let DataTables handle it via AJAX /api/properties
        return "properties/list";
    }

    @GetMapping("/create")
    public String createPropertyForm() {
        return "properties/create";
    }

    @GetMapping("/{id}")
    public String viewProperty(@PathVariable Long id, Model model) {
        model.addAttribute("property", propertyService.getPropertyById(id));
        return "properties/view";
    }

    @GetMapping("/{id}/edit")
    public String editPropertyForm(@PathVariable Long id, Model model) {
        model.addAttribute("property", propertyService.getPropertyById(id));
        return "properties/edit";
    }

    @GetMapping("/edit/{id}")
    public String editPropertyFormAlt(@PathVariable Long id, Model model) {
        model.addAttribute("property", propertyService.getPropertyById(id));
        return "properties/edit";
    }

    @GetMapping("/view/{id}")
    public String viewPropertyAlt(@PathVariable Long id, Model model) {
        model.addAttribute("property", propertyService.getPropertyById(id));
        return "properties/view";
    }
}

