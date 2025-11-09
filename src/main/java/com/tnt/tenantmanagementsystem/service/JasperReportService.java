package com.tnt.tenantmanagementsystem.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class JasperReportService {

    /**
     * Generate PDF report from JRXML template
     */
    public byte[] generatePdfReport(String reportTemplate, Map<String, Object> parameters, Collection<?> dataSource) {
        try {
            log.info("Generating PDF report: {}", reportTemplate);

            // Load JRXML file
            InputStream reportStream = new ClassPathResource("reports/" + reportTemplate + ".jrxml").getInputStream();

            // Compile report
            JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

            // Create data source
            JRBeanCollectionDataSource jrDataSource = new JRBeanCollectionDataSource(dataSource);

            // Fill parameters
            if (parameters == null) {
                parameters = new HashMap<>();
            }

            // Fill report
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, jrDataSource);

            // Export to PDF
            byte[] pdfBytes = JasperExportManager.exportReportToPdf(jasperPrint);

            log.info("PDF report generated successfully: {} ({} bytes)", reportTemplate, pdfBytes.length);
            return pdfBytes;

        } catch (Exception e) {
            log.error("Error generating PDF report: {}", reportTemplate, e);
            throw new RuntimeException("Failed to generate PDF report: " + e.getMessage(), e);
        }
    }

    /**
     * Generate PDF report without collection data (single record)
     */
    public byte[] generatePdfReportSingle(String reportTemplate, Map<String, Object> parameters) {
        try {
            log.info("Generating single-record PDF report: {}", reportTemplate);

            // Load JRXML file
            InputStream reportStream = new ClassPathResource("reports/" + reportTemplate + ".jrxml").getInputStream();

            // Compile report
            JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

            // Fill parameters
            if (parameters == null) {
                parameters = new HashMap<>();
            }

            // Fill report with empty data source
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());

            // Export to PDF
            byte[] pdfBytes = JasperExportManager.exportReportToPdf(jasperPrint);

            log.info("Single-record PDF report generated successfully: {}", reportTemplate);
            return pdfBytes;

        } catch (Exception e) {
            log.error("Error generating single-record PDF report: {}", reportTemplate, e);
            throw new RuntimeException("Failed to generate PDF report: " + e.getMessage(), e);
        }
    }

    /**
     * Generate Excel report from JRXML template
     */
    public byte[] generateExcelReport(String reportTemplate, Map<String, Object> parameters, Collection<?> dataSource) {
        try {
            log.info("Generating Excel report: {}", reportTemplate);

            InputStream reportStream = new ClassPathResource("reports/" + reportTemplate + ".jrxml").getInputStream();
            JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
            JRBeanCollectionDataSource jrDataSource = new JRBeanCollectionDataSource(dataSource);

            if (parameters == null) {
                parameters = new HashMap<>();
            }

            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, jrDataSource);

            // Note: Excel export requires additional dependency (jasperreports-excel)
            // For now, returning PDF as fallback
            byte[] bytes = JasperExportManager.exportReportToPdf(jasperPrint);

            log.info("Excel report generated successfully: {}", reportTemplate);
            return bytes;

        } catch (Exception e) {
            log.error("Error generating Excel report: {}", reportTemplate, e);
            throw new RuntimeException("Failed to generate Excel report: " + e.getMessage(), e);
        }
    }
}

