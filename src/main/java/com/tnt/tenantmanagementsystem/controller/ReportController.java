package com.tnt.tenantmanagementsystem.controller;

import com.tnt.tenantmanagementsystem.dto.PaymentDto;
import com.tnt.tenantmanagementsystem.dto.PropertyDto;
import com.tnt.tenantmanagementsystem.dto.TenantDto;
import com.tnt.tenantmanagementsystem.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER','TENANT')")
public class ReportController {

    private final JasperReportService jasperReportService;
    private final PropertyService propertyService;
    private final TenantService tenantService;
    private final PaymentService paymentService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Generate Properties Report
     */
    @GetMapping("/properties")
    public ResponseEntity<byte[]> generatePropertiesReport() {
        try {
            log.info("Generating properties report");

            List<PropertyDto> properties = propertyService.getAllProperties();

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("reportDate", LocalDateTime.now().format(DATETIME_FORMATTER));
            parameters.put("totalProperties", properties.size());
            parameters.put("availableProperties", (int) properties.stream().filter(PropertyDto::getAvailable).count());
            parameters.put("totalRentValue", properties.stream()
                    .mapToDouble(p -> p.getRentAmount() != null ? p.getRentAmount() : 0.0)
                    .sum());

            byte[] pdfBytes = jasperReportService.generatePdfReport("properties_report", parameters, properties);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(ContentDisposition.builder("attachment")
                    .filename("properties_report_" + LocalDate.now() + ".pdf")
                    .build());

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error generating properties report", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Generate Tenants Report
     */
    @GetMapping("/tenants")
    public ResponseEntity<byte[]> generateTenantsReport() {
        try {
            log.info("Generating tenants report");

            List<TenantDto> tenants = tenantService.getAllTenants();

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("reportDate", LocalDateTime.now().format(DATETIME_FORMATTER));
            parameters.put("totalTenants", tenants.size());
            parameters.put("activeTenants", (int) tenants.stream()
                    .filter(t -> t.getStatus() != null && t.getStatus().toString().equals("ACTIVE"))
                    .count());

            byte[] pdfBytes = jasperReportService.generatePdfReport("tenants_report", parameters, tenants);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(ContentDisposition.builder("attachment")
                    .filename("tenants_report_" + LocalDate.now() + ".pdf")
                    .build());

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error generating tenants report", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Generate Payments Report
     */
    @GetMapping("/payments")
    public ResponseEntity<byte[]> generatePaymentsReport(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        try {
            log.info("Generating payments report");

            List<PaymentDto> payments = paymentService.getAllPayments();

            // Filter by date range if provided
            if (startDate != null && endDate != null) {
                LocalDate start = LocalDate.parse(startDate);
                LocalDate end = LocalDate.parse(endDate);
                payments = payments.stream()
                        .filter(p -> p.getPaymentDate() != null)
                        .filter(p -> !p.getPaymentDate().isBefore(start) && !p.getPaymentDate().isAfter(end))
                        .collect(Collectors.toList());
            }

            double totalAmount = payments.stream()
                    .mapToDouble(p -> p.getAmount() != null ? p.getAmount() : 0.0)
                    .sum();

            double paidAmount = payments.stream()
                    .filter(p -> "PAID".equals(p.getStatus() != null ? p.getStatus().toString() : ""))
                    .mapToDouble(p -> p.getAmount() != null ? p.getAmount() : 0.0)
                    .sum();

            double pendingAmount = totalAmount - paidAmount;

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("reportDate", LocalDateTime.now().format(DATETIME_FORMATTER));
            parameters.put("totalPayments", payments.size());
            parameters.put("totalAmount", totalAmount);
            parameters.put("paidAmount", paidAmount);
            parameters.put("pendingAmount", pendingAmount);
            parameters.put("dateRange", (startDate != null && endDate != null)
                    ? startDate + " to " + endDate
                    : "All Time");

            byte[] pdfBytes = jasperReportService.generatePdfReport("payments_report", parameters, payments);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(ContentDisposition.builder("attachment")
                    .filename("payments_report_" + LocalDate.now() + ".pdf")
                    .build());

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error generating payments report", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Generate Rent Invoice for a specific payment
     */
    @GetMapping("/invoice/{paymentId}")
    public ResponseEntity<byte[]> generateRentInvoice(@PathVariable Long paymentId) {
        try {
            log.info("Generating rent invoice for payment ID: {}", paymentId);

            PaymentDto payment = paymentService.getPaymentById(paymentId);

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("invoiceNumber", "INV-" + payment.getId());
            parameters.put("invoiceDate", LocalDate.now().format(DATE_FORMATTER));
            parameters.put("dueDate", payment.getDueDate() != null ? payment.getDueDate().format(DATE_FORMATTER) : "N/A");
            parameters.put("tenantName", payment.getTenantName() != null ? payment.getTenantName() : "N/A");
            parameters.put("tenantEmail", payment.getTenantEmail() != null ? payment.getTenantEmail() : "N/A");
            parameters.put("tenantPhone", "N/A"); // Add if available in PaymentDto
            parameters.put("tenantAddress", "N/A"); // Add if available in PaymentDto
            parameters.put("propertyName", payment.getPropertyName() != null ? payment.getPropertyName() : "N/A");
            parameters.put("propertyAddress", payment.getPropertyAddress() != null ? payment.getPropertyAddress() : "N/A");
            parameters.put("rentAmount", payment.getAmount());
            parameters.put("totalAmount", payment.getAmount());
            parameters.put("status", payment.getStatus().name());
            parameters.put("paymentMethod", payment.getPaymentMethod() != null ? payment.getPaymentMethod().name() : "N/A");

            byte[] pdfBytes = jasperReportService.generatePdfReportSingle("rent_invoice", parameters);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(ContentDisposition.builder("attachment")
                    .filename("invoice_" + payment.getId() + "_" + LocalDate.now() + ".pdf")
                    .build());

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            log.error("Error generating rent invoice for payment ID: {}", paymentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

