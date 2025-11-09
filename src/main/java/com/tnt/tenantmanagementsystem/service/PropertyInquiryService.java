package com.tnt.tenantmanagementsystem.service;

import com.tnt.tenantmanagementsystem.dto.PropertyInquiryDto;
import com.tnt.tenantmanagementsystem.entity.InquiryStatus;
import com.tnt.tenantmanagementsystem.entity.Property;
import com.tnt.tenantmanagementsystem.entity.PropertyInquiry;
import com.tnt.tenantmanagementsystem.repository.PropertyInquiryRepository;
import com.tnt.tenantmanagementsystem.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyInquiryService {

    private final PropertyInquiryRepository inquiryRepository;
    private final PropertyRepository propertyRepository;
    private final EmailService emailService;

    @Transactional
    public PropertyInquiryDto createInquiry(PropertyInquiryDto dto) {
        PropertyInquiry inquiry = new PropertyInquiry();
        inquiry.setName(dto.getName());
        inquiry.setEmail(dto.getEmail());
        inquiry.setPhone(dto.getPhone());
        inquiry.setMessage(dto.getMessage());
        inquiry.setStatus(InquiryStatus.NEW);

        if (dto.getPropertyId() != null) {
            Property property = propertyRepository.findById(dto.getPropertyId())
                    .orElse(null);
            inquiry.setProperty(property);
        }

        PropertyInquiry savedInquiry = inquiryRepository.save(inquiry);
        log.info("New inquiry created: {} for property: {}", savedInquiry.getId(),
                savedInquiry.getProperty() != null ? savedInquiry.getProperty().getPropertyName() : "General");

        // Send email notification to admin
        sendAdminNotification(savedInquiry);

        // Send confirmation email to customer
        sendCustomerConfirmation(savedInquiry);

        return mapToDto(savedInquiry);
    }

    public List<PropertyInquiryDto> getAllInquiries() {
        return inquiryRepository.findByOrderByInquiryDateDesc().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<PropertyInquiryDto> getInquiriesByStatus(InquiryStatus status) {
        return inquiryRepository.findByStatus(status).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public PropertyInquiryDto getInquiryById(Long id) {
        PropertyInquiry inquiry = inquiryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inquiry not found"));
        return mapToDto(inquiry);
    }

    @Transactional
    public PropertyInquiryDto updateInquiryStatus(Long id, InquiryStatus status, String adminNotes) {
        PropertyInquiry inquiry = inquiryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inquiry not found"));

        InquiryStatus oldStatus = inquiry.getStatus();
        inquiry.setStatus(status);
        if (adminNotes != null) {
            inquiry.setAdminNotes(adminNotes);
        }
        if (status == InquiryStatus.CONTACTED || status == InquiryStatus.COMPLETED) {
            inquiry.setRespondedDate(LocalDateTime.now());
        }

        PropertyInquiry updated = inquiryRepository.save(inquiry);
        log.info("Inquiry {} status updated from {} to {}", id, oldStatus, status);

        // Send status update email to customer
        sendStatusUpdateEmail(updated, oldStatus, status);

        return mapToDto(updated);
    }

    @Transactional
    public void deleteInquiry(Long id) {
        inquiryRepository.deleteById(id);
        log.info("Inquiry {} deleted", id);
    }

    private void sendAdminNotification(PropertyInquiry inquiry) {
        try {
            String subject = "🔔 New Property Inquiry - " +
                (inquiry.getProperty() != null ? inquiry.getProperty().getPropertyName() : "General Inquiry");

            String htmlContent = buildAdminNotificationTemplate(inquiry);
            emailService.sendHtmlEmail("OmprakashreddySaggam@gmail.com", subject, htmlContent);

            log.info("Admin notification email sent for inquiry ID: {}", inquiry.getId());
        } catch (Exception e) {
            log.error("Failed to send admin notification email", e);
        }
    }

    private void sendCustomerConfirmation(PropertyInquiry inquiry) {
        try {
            String subject = "✅ Thank You For Your Inquiry - TMS Premium Properties";

            String htmlContent = buildCustomerConfirmationTemplate(inquiry);
            emailService.sendHtmlEmail(inquiry.getEmail(), subject, htmlContent);

            log.info("Customer confirmation email sent to: {}", inquiry.getEmail());
        } catch (Exception e) {
            log.error("Failed to send customer confirmation email", e);
        }
    }

    private String buildAdminNotificationTemplate(PropertyInquiry inquiry) {
        String propertySection = "";
        if (inquiry.getProperty() != null) {
            propertySection = String.format(
                "<div style='background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); padding: 30px; border-radius: 12px; margin: 20px 0;'>" +
                "  <h2 style='color: white; margin: 0 0 20px 0; font-size: 24px;'>📍 Property Details</h2>" +
                "  <div style='background: rgba(255,255,255,0.95); padding: 20px; border-radius: 8px;'>" +
                "    <p style='margin: 8px 0; color: #333; font-size: 16px;'><strong>Property:</strong> %s</p>" +
                "    <p style='margin: 8px 0; color: #333; font-size: 16px;'><strong>Address:</strong> %s</p>" +
                "    <p style='margin: 8px 0; color: #333; font-size: 16px;'><strong>Rent:</strong> <span style='color: #f59e0b; font-weight: bold;'>€%s/month</span></p>" +
                "  </div>" +
                "</div>",
                inquiry.getProperty().getPropertyName(),
                inquiry.getProperty().getAddress(),
                inquiry.getProperty().getRentAmount()
            );
        } else {
            propertySection =
                "<div style='background: #f3f4f6; padding: 20px; border-radius: 8px; margin: 20px 0;'>" +
                "  <p style='margin: 0; color: #6b7280; font-size: 16px;'><strong>Type:</strong> General Inquiry</p>" +
                "</div>";
        }

        return String.format(
            "<!DOCTYPE html>" +
            "<html>" +
            "<head><meta charset='UTF-8'></head>" +
            "<body style='margin: 0; padding: 0; font-family: Arial, sans-serif; background-color: #f3f4f6;'>" +
            "  <div style='max-width: 600px; margin: 0 auto; background-color: #ffffff;'>" +
            "    <!-- Header -->" +
            "    <div style='background: linear-gradient(135deg, #1f2937 0%%, #111827 100%%); padding: 40px; text-align: center;'>" +
            "      <h1 style='color: #ffffff; margin: 0; font-size: 32px;'>🔔 New Inquiry Alert</h1>" +
            "      <p style='color: #d1d5db; margin: 10px 0 0 0; font-size: 16px;'>TMS - Property Management</p>" +
            "    </div>" +
            "    " +
            "    <!-- Content -->" +
            "    <div style='padding: 40px;'>" +
            "      <div style='background: #fef3c7; border-left: 4px solid #f59e0b; padding: 20px; border-radius: 8px; margin-bottom: 30px;'>" +
            "        <p style='margin: 0; color: #92400e; font-size: 16px; font-weight: bold;'>⚡ Action Required</p>" +
            "        <p style='margin: 5px 0 0 0; color: #78350f; font-size: 14px;'>A new inquiry has been submitted. Please respond within 24 hours.</p>" +
            "      </div>" +
            "      " +
            "      %s" +
            "      " +
            "      <!-- Customer Details -->" +
            "      <div style='background: #f9fafb; padding: 25px; border-radius: 12px; margin: 20px 0;'>" +
            "        <h3 style='color: #1f2937; margin: 0 0 20px 0; font-size: 20px;'>👤 Customer Information</h3>" +
            "        <table style='width: 100%%; border-collapse: collapse;'>" +
            "          <tr>" +
            "            <td style='padding: 12px 0; border-bottom: 1px solid #e5e7eb;'><strong style='color: #6b7280;'>Name:</strong></td>" +
            "            <td style='padding: 12px 0; border-bottom: 1px solid #e5e7eb; text-align: right; color: #1f2937; font-weight: 600;'>%s</td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td style='padding: 12px 0; border-bottom: 1px solid #e5e7eb;'><strong style='color: #6b7280;'>Email:</strong></td>" +
            "            <td style='padding: 12px 0; border-bottom: 1px solid #e5e7eb; text-align: right;'><a href='mailto:%s' style='color: #667eea; text-decoration: none;'>%s</a></td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td style='padding: 12px 0; border-bottom: 1px solid #e5e7eb;'><strong style='color: #6b7280;'>Phone:</strong></td>" +
            "            <td style='padding: 12px 0; border-bottom: 1px solid #e5e7eb; text-align: right;'><a href='tel:%s' style='color: #667eea; text-decoration: none;'>%s</a></td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td style='padding: 12px 0;'><strong style='color: #6b7280;'>Inquiry Date:</strong></td>" +
            "            <td style='padding: 12px 0; text-align: right; color: #1f2937;'>%s</td>" +
            "          </tr>" +
            "        </table>" +
            "      </div>" +
            "      " +
            "      <!-- Message -->" +
            "      <div style='background: #eff6ff; padding: 25px; border-radius: 12px; border: 2px solid #dbeafe; margin: 20px 0;'>" +
            "        <h3 style='color: #1e40af; margin: 0 0 15px 0; font-size: 18px;'>💬 Customer Message</h3>" +
            "        <p style='margin: 0; color: #1f2937; line-height: 1.6; font-size: 15px;'>%s</p>" +
            "      </div>" +
            "      " +
            "      <!-- Action Button -->" +
            "      <div style='text-align: center; margin: 30px 0;'>" +
            "        <a href='http://localhost:8080/inquiries' style='display: inline-block; background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: white; padding: 16px 40px; text-decoration: none; border-radius: 8px; font-weight: bold; font-size: 16px; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>View in Dashboard</a>" +
            "      </div>" +
            "    </div>" +
            "    " +
            "    <!-- Footer -->" +
            "    <div style='background: #f9fafb; padding: 30px; text-align: center; border-top: 1px solid #e5e7eb;'>" +
            "      <p style='margin: 0 0 10px 0; color: #6b7280; font-size: 14px;'>TMS - Premium Property Management System</p>" +
            "      <p style='margin: 0; color: #9ca3af; font-size: 12px;'>This is an automated notification. Please do not reply to this email.</p>" +
            "    </div>" +
            "  </div>" +
            "</body>" +
            "</html>",
            propertySection,
            inquiry.getName(),
            inquiry.getEmail(),
            inquiry.getEmail(),
            inquiry.getPhone(),
            inquiry.getPhone(),
            inquiry.getInquiryDate().toString(),
            inquiry.getMessage() != null ? inquiry.getMessage() : "No message provided"
        );
    }

    private String buildCustomerConfirmationTemplate(PropertyInquiry inquiry) {
        String propertySection = "";
        if (inquiry.getProperty() != null) {
            propertySection = String.format(
                "<div style='background: linear-gradient(135deg, #10b981 0%%, #059669 100%%); padding: 30px; border-radius: 12px; margin: 25px 0;'>" +
                "  <h2 style='color: white; margin: 0 0 20px 0; font-size: 22px;'>🏡 Your Selected Property</h2>" +
                "  <div style='background: rgba(255,255,255,0.95); padding: 25px; border-radius: 8px;'>" +
                "    <h3 style='margin: 0 0 15px 0; color: #1f2937; font-size: 20px;'>%s</h3>" +
                "    <p style='margin: 8px 0; color: #6b7280; font-size: 15px;'><strong>📍 Address:</strong> %s</p>" +
                "    <div style='margin-top: 15px; padding-top: 15px; border-top: 1px solid #e5e7eb;'>" +
                "      <p style='margin: 0; color: #059669; font-size: 24px; font-weight: bold;'>€%s<span style='font-size: 16px; color: #6b7280;'>/month</span></p>" +
                "    </div>" +
                "  </div>" +
                "</div>",
                inquiry.getProperty().getPropertyName(),
                inquiry.getProperty().getAddress(),
                inquiry.getProperty().getRentAmount()
            );
        }

        return String.format(
            "<!DOCTYPE html>" +
            "<html>" +
            "<head><meta charset='UTF-8'></head>" +
            "<body style='margin: 0; padding: 0; font-family: Arial, sans-serif; background-color: #f3f4f6;'>" +
            "  <div style='max-width: 600px; margin: 0 auto; background-color: #ffffff;'>" +
            "    <!-- Header -->" +
            "    <div style='background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); padding: 50px 40px; text-align: center;'>" +
            "      <div style='background: white; width: 80px; height: 80px; border-radius: 50%%; margin: 0 auto 20px; display: flex; align-items: center; justify-content: center; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>" +
            "        <span style='font-size: 40px;'>✅</span>" +
            "      </div>" +
            "      <h1 style='color: #ffffff; margin: 0; font-size: 32px;'>Thank You!</h1>" +
            "      <p style='color: #e0e7ff; margin: 15px 0 0 0; font-size: 18px;'>Your inquiry has been received</p>" +
            "    </div>" +
            "    " +
            "    <!-- Content -->" +
            "    <div style='padding: 40px;'>" +
            "      <div style='text-align: center; margin-bottom: 30px;'>" +
            "        <h2 style='color: #1f2937; margin: 0 0 15px 0; font-size: 26px;'>Dear %s,</h2>" +
            "        <p style='color: #6b7280; font-size: 16px; line-height: 1.6; margin: 0;'>Thank you for your interest in our property. We have received your inquiry and our team will contact you within <strong style='color: #667eea;'>24 hours</strong>.</p>" +
            "      </div>" +
            "      " +
            "      %s" +
            "      " +
            "      <!-- What Happens Next -->" +
            "      <div style='background: #f0fdf4; padding: 25px; border-radius: 12px; border-left: 4px solid #10b981; margin: 25px 0;'>" +
            "        <h3 style='color: #065f46; margin: 0 0 20px 0; font-size: 20px;'>📋 What Happens Next?</h3>" +
            "        <div style='margin: 15px 0;'>" +
            "          <div style='display: flex; align-items: start; margin: 15px 0;'>" +
            "            <span style='background: #10b981; color: white; width: 30px; height: 30px; border-radius: 50%%; display: inline-flex; align-items: center; justify-content: center; margin-right: 15px; flex-shrink: 0; font-weight: bold;'>1</span>" +
            "            <p style='margin: 0; color: #1f2937; line-height: 1.8;'><strong>Review:</strong> Our team will review your inquiry</p>" +
            "          </div>" +
            "          <div style='display: flex; align-items: start; margin: 15px 0;'>" +
            "            <span style='background: #10b981; color: white; width: 30px; height: 30px; border-radius: 50%%; display: inline-flex; align-items: center; justify-content: center; margin-right: 15px; flex-shrink: 0; font-weight: bold;'>2</span>" +
            "            <p style='margin: 0; color: #1f2937; line-height: 1.8;'><strong>Contact:</strong> We'll reach out to you via email or phone</p>" +
            "          </div>" +
            "          <div style='display: flex; align-items: start; margin: 15px 0;'>" +
            "            <span style='background: #10b981; color: white; width: 30px; height: 30px; border-radius: 50%%; display: inline-flex; align-items: center; justify-content: center; margin-right: 15px; flex-shrink: 0; font-weight: bold;'>3</span>" +
            "            <p style='margin: 0; color: #1f2937; line-height: 1.8;'><strong>Schedule:</strong> Arrange a viewing at your convenience</p>" +
            "          </div>" +
            "        </div>" +
            "      </div>" +
            "      " +
            "      <!-- Your Inquiry Details -->" +
            "      <div style='background: #f9fafb; padding: 25px; border-radius: 12px; margin: 25px 0;'>" +
            "        <h3 style='color: #1f2937; margin: 0 0 20px 0; font-size: 18px;'>📝 Your Inquiry Details</h3>" +
            "        <table style='width: 100%%; border-collapse: collapse;'>" +
            "          <tr>" +
            "            <td style='padding: 10px 0; color: #6b7280;'><strong>Name:</strong></td>" +
            "            <td style='padding: 10px 0; color: #1f2937; text-align: right;'>%s</td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td style='padding: 10px 0; color: #6b7280;'><strong>Email:</strong></td>" +
            "            <td style='padding: 10px 0; color: #1f2937; text-align: right;'>%s</td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td style='padding: 10px 0; color: #6b7280;'><strong>Phone:</strong></td>" +
            "            <td style='padding: 10px 0; color: #1f2937; text-align: right;'>%s</td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td style='padding: 10px 0; color: #6b7280;'><strong>Message:</strong></td>" +
            "            <td style='padding: 10px 0; color: #1f2937; text-align: right;'>%s</td>" +
            "          </tr>" +
            "        </table>" +
            "      </div>" +
            "      " +
            "      <!-- Contact Info -->" +
            "      <div style='background: linear-gradient(135deg, #fef3c7 0%%, #fde68a 100%%); padding: 25px; border-radius: 12px; margin: 25px 0;'>" +
            "        <h3 style='color: #78350f; margin: 0 0 15px 0; font-size: 18px;'>📞 Need Immediate Assistance?</h3>" +
            "        <p style='margin: 0 0 10px 0; color: #92400e; font-size: 15px;'><strong>Call us:</strong> <a href='tel:+33123456789' style='color: #92400e; text-decoration: none; font-weight: bold;'>+33 1 23 45 67 89</a></p>" +
            "        <p style='margin: 0; color: #92400e; font-size: 15px;'><strong>Email:</strong> <a href='mailto:contact@tms-france.fr' style='color: #92400e; text-decoration: none; font-weight: bold;'>contact@tms-france.fr</a></p>" +
            "      </div>" +
            "    </div>" +
            "    " +
            "    <!-- Footer -->" +
            "    <div style='background: #1f2937; padding: 40px; text-align: center;'>" +
            "      <p style='margin: 0 0 10px 0; color: #d1d5db; font-size: 16px; font-weight: bold;'>TMS - Premium Property Management</p>" +
            "      <p style='margin: 0 0 20px 0; color: #9ca3af; font-size: 14px;'>Your trusted partner in finding the perfect home</p>" +
            "      <div style='margin: 20px 0;'>" +
            "        <a href='http://localhost:8080' style='color: #60a5fa; text-decoration: none; margin: 0 10px; font-size: 14px;'>Browse Properties</a>" +
            "        <span style='color: #6b7280;'>|</span>" +
            "        <a href='http://localhost:8080#contact' style='color: #60a5fa; text-decoration: none; margin: 0 10px; font-size: 14px;'>Contact Us</a>" +
            "      </div>" +
            "      <p style='margin: 20px 0 0 0; color: #6b7280; font-size: 12px;'>© 2025 TMS. All rights reserved.</p>" +
            "    </div>" +
            "  </div>" +
            "</body>" +
            "</html>",
            inquiry.getName(),
            propertySection,
            inquiry.getName(),
            inquiry.getEmail(),
            inquiry.getPhone(),
            inquiry.getMessage() != null ? inquiry.getMessage() : "Property viewing request"
        );
    }

    private PropertyInquiryDto mapToDto(PropertyInquiry inquiry) {
        PropertyInquiryDto dto = new PropertyInquiryDto();
        dto.setId(inquiry.getId());
        dto.setName(inquiry.getName());
        dto.setEmail(inquiry.getEmail());
        dto.setPhone(inquiry.getPhone());
        dto.setMessage(inquiry.getMessage());
        dto.setStatus(inquiry.getStatus());
        dto.setInquiryDate(inquiry.getInquiryDate());
        dto.setRespondedDate(inquiry.getRespondedDate());
        dto.setAdminNotes(inquiry.getAdminNotes());
        dto.setCreatedAt(inquiry.getCreatedAt());

        if (inquiry.getProperty() != null) {
            dto.setPropertyId(inquiry.getProperty().getId());
            dto.setPropertyName(inquiry.getProperty().getPropertyName());
        }

        return dto;
    }

    private void sendStatusUpdateEmail(PropertyInquiry inquiry, InquiryStatus oldStatus, InquiryStatus newStatus) {
        try {
            String subject = getStatusUpdateSubject(newStatus);
            String htmlContent = buildStatusUpdateTemplate(inquiry, oldStatus, newStatus);

            emailService.sendHtmlEmail(inquiry.getEmail(), subject, htmlContent);
            log.info("Status update email sent to {} for inquiry {}", inquiry.getEmail(), inquiry.getId());
        } catch (Exception e) {
            log.error("Failed to send status update email for inquiry {}", inquiry.getId(), e);
        }
    }

    private String getStatusUpdateSubject(InquiryStatus status) {
        return switch (status) {
            case NEW -> "📩 Your Inquiry Has Been Received - TMS";
            case CONTACTED -> "📞 We've Reached Out - Your Inquiry Update";
            case IN_PROGRESS -> "⏳ Your Inquiry Is In Progress - TMS";
            case COMPLETED -> "✅ Your Inquiry Has Been Completed - TMS";
            case CLOSED -> "📋 Your Inquiry Has Been Closed - TMS";
        };
    }

    private String buildStatusUpdateTemplate(PropertyInquiry inquiry, InquiryStatus oldStatus, InquiryStatus newStatus) {
        String statusInfo = getStatusInfo(newStatus);
        String statusColor = getStatusColor(newStatus);
        String statusIcon = getStatusIcon(newStatus);
        String statusMessage = getStatusMessage(newStatus);
        String nextSteps = getNextSteps(newStatus);

        String propertySection = "";
        if (inquiry.getProperty() != null) {
            propertySection = String.format(
                "<div style='background: #f9fafb; padding: 25px; border-radius: 12px; margin: 25px 0; border-left: 4px solid %s;'>" +
                "  <h3 style='color: #1f2937; margin: 0 0 15px 0; font-size: 18px;'>🏡 Property Information</h3>" +
                "  <p style='margin: 5px 0; color: #374151; font-size: 15px;'><strong>Name:</strong> %s</p>" +
                "  <p style='margin: 5px 0; color: #374151; font-size: 15px;'><strong>Address:</strong> %s</p>" +
                "  <p style='margin: 5px 0; color: #374151; font-size: 15px;'><strong>Rent:</strong> <span style='color: #f59e0b; font-weight: bold;'>€%s/month</span></p>" +
                "</div>",
                statusColor,
                inquiry.getProperty().getPropertyName(),
                inquiry.getProperty().getAddress(),
                inquiry.getProperty().getRentAmount()
            );
        }

        String adminNotesSection = "";
        if (inquiry.getAdminNotes() != null && !inquiry.getAdminNotes().trim().isEmpty()) {
            adminNotesSection = String.format(
                "<div style='background: #fef3c7; padding: 20px; border-radius: 12px; border-left: 4px solid #f59e0b; margin: 25px 0;'>" +
                "  <h3 style='color: #92400e; margin: 0 0 10px 0; font-size: 18px;'>📝 Note from Our Team</h3>" +
                "  <p style='margin: 0; color: #78350f; font-size: 15px; line-height: 1.6;'>%s</p>" +
                "</div>",
                inquiry.getAdminNotes()
            );
        }

        return String.format(
            "<!DOCTYPE html>" +
            "<html>" +
            "<head><meta charset='UTF-8'></head>" +
            "<body style='margin: 0; padding: 0; font-family: Arial, sans-serif; background-color: #f3f4f6;'>" +
            "  <div style='max-width: 600px; margin: 0 auto; background-color: #ffffff;'>" +
            "    " +
            "    <!-- Header -->" +
            "    <div style='background: linear-gradient(135deg, %s 0%%, %s 100%%); padding: 50px 40px; text-align: center;'>" +
            "      <div style='background: white; width: 80px; height: 80px; border-radius: 50%%; margin: 0 auto 20px; display: flex; align-items: center; justify-content: center; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>" +
            "        <span style='font-size: 40px;'>%s</span>" +
            "      </div>" +
            "      <h1 style='color: #ffffff; margin: 0; font-size: 32px;'>Inquiry Status Update</h1>" +
            "      <p style='color: rgba(255,255,255,0.9); margin: 15px 0 0 0; font-size: 18px;'>%s</p>" +
            "    </div>" +
            "    " +
            "    <!-- Content -->" +
            "    <div style='padding: 40px;'>" +
            "      <div style='text-align: center; margin-bottom: 30px;'>" +
            "        <h2 style='color: #1f2937; margin: 0 0 15px 0; font-size: 26px;'>Dear %s,</h2>" +
            "        <p style='color: #6b7280; font-size: 16px; line-height: 1.6; margin: 0;'>%s</p>" +
            "      </div>" +
            "      " +
            "      <!-- Status Badge -->" +
            "      <div style='text-align: center; margin: 30px 0;'>" +
            "        <div style='display: inline-block; background: %s; color: white; padding: 15px 40px; border-radius: 50px; font-size: 18px; font-weight: bold; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>" +
            "          %s %s" +
            "        </div>" +
            "      </div>" +
            "      " +
            "      %s" +
            "      %s" +
            "      " +
            "      <!-- Next Steps -->" +
            "      <div style='background: linear-gradient(135deg, #eff6ff 0%%, #dbeafe 100%%); padding: 25px; border-radius: 12px; margin: 25px 0;'>" +
            "        <h3 style='color: #1e40af; margin: 0 0 15px 0; font-size: 20px;'>📋 What Happens Next?</h3>" +
            "        <p style='margin: 0; color: #1f2937; line-height: 1.8; font-size: 15px;'>%s</p>" +
            "      </div>" +
            "      " +
            "      <!-- Inquiry Details -->" +
            "      <div style='background: #f9fafb; padding: 25px; border-radius: 12px; margin: 25px 0;'>" +
            "        <h3 style='color: #1f2937; margin: 0 0 20px 0; font-size: 18px;'>📌 Your Inquiry Details</h3>" +
            "        <table style='width: 100%%; border-collapse: collapse;'>" +
            "          <tr>" +
            "            <td style='padding: 10px 0; color: #6b7280;'><strong>Inquiry ID:</strong></td>" +
            "            <td style='padding: 10px 0; color: #1f2937; text-align: right;'>#%s</td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td style='padding: 10px 0; color: #6b7280;'><strong>Submitted On:</strong></td>" +
            "            <td style='padding: 10px 0; color: #1f2937; text-align: right;'>%s</td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td style='padding: 10px 0; color: #6b7280;'><strong>Previous Status:</strong></td>" +
            "            <td style='padding: 10px 0; color: #6b7280; text-align: right;'>%s</td>" +
            "          </tr>" +
            "          <tr>" +
            "            <td style='padding: 10px 0; color: #6b7280;'><strong>Current Status:</strong></td>" +
            "            <td style='padding: 10px 0; color: %s; text-align: right; font-weight: bold;'>%s</td>" +
            "          </tr>" +
            "        </table>" +
            "      </div>" +
            "      " +
            "      <!-- Contact Section -->" +
            "      <div style='background: linear-gradient(135deg, #fef3c7 0%%, #fde68a 100%%); padding: 25px; border-radius: 12px; margin: 25px 0;'>" +
            "        <h3 style='color: #78350f; margin: 0 0 15px 0; font-size: 18px;'>📞 Questions or Concerns?</h3>" +
            "        <p style='margin: 0 0 10px 0; color: #92400e; font-size: 15px;'><strong>Call us:</strong> <a href='tel:+33123456789' style='color: #92400e; text-decoration: none; font-weight: bold;'>+33 1 23 45 67 89</a></p>" +
            "        <p style='margin: 0; color: #92400e; font-size: 15px;'><strong>Email:</strong> <a href='mailto:contact@tms-france.fr' style='color: #92400e; text-decoration: none; font-weight: bold;'>contact@tms-france.fr</a></p>" +
            "      </div>" +
            "      " +
            "      <!-- Call to Action -->" +
            "      <div style='text-align: center; margin: 30px 0;'>" +
            "        <a href='http://localhost:8080' style='display: inline-block; background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: white; padding: 16px 40px; text-decoration: none; border-radius: 8px; font-weight: bold; font-size: 16px; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>Browse More Properties</a>" +
            "      </div>" +
            "    </div>" +
            "    " +
            "    <!-- Footer -->" +
            "    <div style='background: #1f2937; padding: 40px; text-align: center;'>" +
            "      <p style='margin: 0 0 10px 0; color: #d1d5db; font-size: 16px; font-weight: bold;'>TMS - Premium Property Management</p>" +
            "      <p style='margin: 0 0 20px 0; color: #9ca3af; font-size: 14px;'>Your trusted partner in finding the perfect home</p>" +
            "      <div style='margin: 20px 0;'>" +
            "        <a href='http://localhost:8080' style='color: #60a5fa; text-decoration: none; margin: 0 10px; font-size: 14px;'>Browse Properties</a>" +
            "        <span style='color: #6b7280;'>|</span>" +
            "        <a href='http://localhost:8080#contact' style='color: #60a5fa; text-decoration: none; margin: 0 10px; font-size: 14px;'>Contact Us</a>" +
            "      </div>" +
            "      <p style='margin: 20px 0 0 0; color: #6b7280; font-size: 12px;'>© 2025 TMS. All rights reserved.</p>" +
            "    </div>" +
            "  </div>" +
            "</body>" +
            "</html>",
            statusColor, darkenColor(statusColor), // Header gradient
            statusIcon, // Icon
            statusInfo, // Header subtitle
            inquiry.getName(), // Greeting
            statusMessage, // Main message
            statusColor, // Badge background
            statusIcon, // Badge icon
            newStatus.toString().replace("_", " "), // Badge text
            propertySection, // Property details
            adminNotesSection, // Admin notes
            nextSteps, // Next steps
            inquiry.getId(), // Inquiry ID
            inquiry.getInquiryDate().toString(), // Submitted date
            oldStatus != null ? oldStatus.toString().replace("_", " ") : "N/A", // Old status
            statusColor, // Current status color
            newStatus.toString().replace("_", " ") // Current status
        );
    }

    private String getStatusColor(InquiryStatus status) {
        return switch (status) {
            case NEW -> "#3b82f6"; // Blue
            case CONTACTED -> "#f59e0b"; // Yellow/Orange
            case IN_PROGRESS -> "#8b5cf6"; // Purple
            case COMPLETED -> "#10b981"; // Green
            case CLOSED -> "#6b7280"; // Gray
        };
    }

    private String getStatusIcon(InquiryStatus status) {
        return switch (status) {
            case NEW -> "📩";
            case CONTACTED -> "📞";
            case IN_PROGRESS -> "⏳";
            case COMPLETED -> "✅";
            case CLOSED -> "📋";
        };
    }

    private String getStatusInfo(InquiryStatus status) {
        return switch (status) {
            case NEW -> "Your inquiry has been received";
            case CONTACTED -> "We've reached out to you";
            case IN_PROGRESS -> "We're working on your inquiry";
            case COMPLETED -> "Your inquiry has been completed";
            case CLOSED -> "This inquiry has been closed";
        };
    }

    private String getStatusMessage(InquiryStatus status) {
        return switch (status) {
            case NEW -> "We have received your property inquiry and it's now in our system. Our team will review it shortly.";
            case CONTACTED -> "Great news! We've reached out to you regarding your property inquiry. Please check your phone and email for our message.";
            case IN_PROGRESS -> "Your inquiry is currently being processed by our team. We're working hard to provide you with the best service possible.";
            case COMPLETED -> "Wonderful! Your inquiry has been successfully completed. We hope we were able to assist you with your property needs.";
            case CLOSED -> "This inquiry has been marked as closed. If you have any new questions or would like to submit another inquiry, please feel free to contact us.";
        };
    }

    private String getNextSteps(InquiryStatus status) {
        return switch (status) {
            case NEW -> "Our team is reviewing your inquiry. You can expect to hear from us within 24 hours. We'll contact you via email or phone to discuss your requirements in detail.";
            case CONTACTED -> "Please check your email inbox and phone for our message. If you haven't received anything yet, it may take a few more hours. Feel free to call us if you have any urgent questions.";
            case IN_PROGRESS -> "We're actively working on finding the perfect property for you or scheduling a viewing. You may receive additional updates as we progress. Stay tuned!";
            case COMPLETED -> "Thank you for choosing TMS! If you need any further assistance or have additional questions, don't hesitate to reach out. We're always here to help you find your perfect home.";
            case CLOSED -> "This inquiry is now closed. If you'd like to reopen it or have new requirements, please submit a new inquiry or contact us directly. We'd love to help you again!";
        };
    }

    private String darkenColor(String color) {
        // Simple darkening by returning a predefined darker version
        return switch (color) {
            case "#3b82f6" -> "#2563eb"; // Blue darker
            case "#f59e0b" -> "#d97706"; // Orange darker
            case "#8b5cf6" -> "#7c3aed"; // Purple darker
            case "#10b981" -> "#059669"; // Green darker
            case "#6b7280" -> "#4b5563"; // Gray darker
            default -> color;
        };
    }
}

