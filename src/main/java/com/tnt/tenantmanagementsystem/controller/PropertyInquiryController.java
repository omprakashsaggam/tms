package com.tnt.tenantmanagementsystem.controller;

import com.tnt.tenantmanagementsystem.dto.PropertyInquiryDto;
import com.tnt.tenantmanagementsystem.entity.InquiryStatus;
import com.tnt.tenantmanagementsystem.service.PropertyInquiryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inquiries")
@RequiredArgsConstructor
@Slf4j
public class PropertyInquiryController {

    private final PropertyInquiryService inquiryService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<PropertyInquiryDto>> getAllInquiries() {
        log.info("GET /api/inquiries - Fetching all inquiries");
        try {
            List<PropertyInquiryDto> inquiries = inquiryService.getAllInquiries();
            log.info("Found {} inquiries", inquiries.size());
            return ResponseEntity.ok(inquiries);
        } catch (Exception e) {
            log.error("Error fetching inquiries", e);
            throw e;
        }
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<PropertyInquiryDto>> getInquiriesByStatus(@PathVariable InquiryStatus status) {
        log.info("GET /api/inquiries/status/{} - Fetching inquiries by status", status);
        return ResponseEntity.ok(inquiryService.getInquiriesByStatus(status));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PropertyInquiryDto> getInquiryById(@PathVariable Long id) {
        log.info("GET /api/inquiries/{} - Fetching inquiry", id);
        return ResponseEntity.ok(inquiryService.getInquiryById(id));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<PropertyInquiryDto> updateInquiryStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        
        log.info("PUT /api/inquiries/{}/status - Updating status", id);
        InquiryStatus status = InquiryStatus.valueOf(request.get("status"));
        String adminNotes = request.get("adminNotes");
        
        return ResponseEntity.ok(inquiryService.updateInquiryStatus(id, status, adminNotes));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteInquiry(@PathVariable Long id) {
        log.info("DELETE /api/inquiries/{} - Deleting inquiry", id);
        inquiryService.deleteInquiry(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Inquiry deleted successfully");
        return ResponseEntity.ok(response);
    }
}

