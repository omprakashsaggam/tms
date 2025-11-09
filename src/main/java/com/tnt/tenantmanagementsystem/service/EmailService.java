package com.tnt.tenantmanagementsystem.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private static final String FROM_EMAIL = "OmprakashreddySaggam@gmail.com";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");

    public void sendTenantWelcomeEmail(String toEmail, String fullName, String username, String temporaryPassword) {
        try {
            String subject = "Welcome to Tenant Management System - Your Account Details";
            String htmlContent = buildWelcomeEmailTemplate(fullName, username, temporaryPassword);
            sendHtmlEmail(toEmail, subject, htmlContent);
            log.info("Welcome email sent successfully to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send welcome email to: {}", toEmail, e);
        }
    }

    public void sendTenantCreatedNotification(String adminEmail, String tenantName, String tenantEmail) {
        try {
            String subject = "New Tenant Account Created";
            String htmlContent = buildTenantCreatedNotificationTemplate(tenantName, tenantEmail);
            sendHtmlEmail(adminEmail, subject, htmlContent);
            log.info("Tenant creation notification sent to admin: {}", adminEmail);
        } catch (Exception e) {
            log.error("Failed to send tenant creation notification", e);
        }
    }

    public void sendMaintenanceRequestNotification(String toEmail, String tenantName, String description, String priority) {
        try {
            String subject = "New Maintenance Request Submitted";
            String htmlContent = buildMaintenanceRequestTemplate(tenantName, description, priority);
            sendHtmlEmail(toEmail, subject, htmlContent);
            log.info("Maintenance request notification sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send maintenance request notification", e);
        }
    }

    public void sendMaintenanceStatusUpdateEmail(String toEmail, String tenantName, String description, String oldStatus, String newStatus) {
        try {
            String subject = "Maintenance Request Status Updated";
            String htmlContent = buildMaintenanceStatusUpdateTemplate(tenantName, description, oldStatus, newStatus);
            sendHtmlEmail(toEmail, subject, htmlContent);
            log.info("Maintenance status update email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send maintenance status update email", e);
        }
    }

    public void sendPaymentConfirmationEmail(String toEmail, String tenantName, Double amount, String paymentMethod, String transactionId) {
        try {
            String subject = "Payment Confirmation - Tenant Management System";
            String htmlContent = buildPaymentConfirmationTemplate(tenantName, amount, paymentMethod, transactionId);
            sendHtmlEmail(toEmail, subject, htmlContent);
            log.info("Payment confirmation email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send payment confirmation email", e);
        }
    }

    public void sendPaymentReminderEmail(String toEmail, String tenantName, Double amount, String dueDate) {
        try {
            String subject = "Payment Reminder - Rent Due";
            String htmlContent = buildPaymentReminderTemplate(tenantName, amount, dueDate);
            sendHtmlEmail(toEmail, subject, htmlContent);
            log.info("Payment reminder email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send payment reminder email", e);
        }
    }

    public void sendPaymentReminderWithLink(String toEmail, String tenantName, Double amount, String dueDate, String paymentLink) {
        try {
            String subject = "Payment Reminder - Rent Due Soon";
            String htmlContent = buildPaymentReminderWithLinkTemplate(tenantName, amount, dueDate, paymentLink);
            sendHtmlEmail(toEmail, subject, htmlContent);
            log.info("Payment reminder with link sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send payment reminder with link", e);
        }
    }

    public void sendLeaseExpiryReminderEmail(String toEmail, String tenantName, String expiryDate) {
        try {
            String subject = "Lease Expiry Reminder";
            String htmlContent = buildLeaseExpiryReminderTemplate(tenantName, expiryDate);
            sendHtmlEmail(toEmail, subject, htmlContent);
            log.info("Lease expiry reminder email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send lease expiry reminder email", e);
        }
    }

    public void sendPropertyAssignmentEmail(String toEmail, String tenantName, String propertyName, String address) {
        try {
            String subject = "Property Assignment Confirmation";
            String htmlContent = buildPropertyAssignmentTemplate(tenantName, propertyName, address);
            sendHtmlEmail(toEmail, subject, htmlContent);
            log.info("Property assignment email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send property assignment email", e);
        }
    }

    public void sendHtmlEmail(String to, String subject, String htmlContent) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(FROM_EMAIL);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);

        mailSender.send(message);
    }

    public void sendSimpleEmail(String to, String subject, String content) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(FROM_EMAIL);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, false); // false = plain text

            mailSender.send(message);
            log.info("Simple email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send simple email to: {}", to, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }

    private String buildWelcomeEmailTemplate(String fullName, String username, String temporaryPassword) {
        return getEmailHeader() +
                "<div style='background-color: #f8f9fa; padding: 40px 20px;'>" +
                "  <div style='max-width: 600px; margin: 0 auto; background-color: white; border-radius: 10px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>" +
                "    <div style='background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 40px; text-align: center;'>" +
                "      <h1 style='color: white; margin: 0; font-size: 28px;'>Welcome to TMS!</h1>" +
                "    </div>" +
                "    <div style='padding: 40px;'>" +
                "      <p style='font-size: 16px; color: #333; margin-bottom: 20px;'>Dear " + fullName + ",</p>" +
                "      <p style='font-size: 16px; color: #333; line-height: 1.6; margin-bottom: 30px;'>" +
                "        Welcome to the Tenant Management System! Your account has been successfully created by the administrator. Below are your login credentials:" +
                "      </p>" +
                "      <div style='background-color: #f8f9fa; border-left: 4px solid #667eea; padding: 20px; margin-bottom: 30px; border-radius: 5px;'>" +
                "        <p style='margin: 0 0 10px 0; color: #666;'><strong style='color: #333;'>Username:</strong> " + username + "</p>" +
                "        <p style='margin: 0; color: #666;'><strong style='color: #333;'>Temporary Password:</strong> <code style='background-color: #fff; padding: 5px 10px; border-radius: 3px; color: #e74c3c; font-weight: bold;'>" + temporaryPassword + "</code></p>" +
                "      </div>" +
                "      <div style='background-color: #fff3cd; border: 1px solid #ffc107; padding: 15px; margin-bottom: 30px; border-radius: 5px;'>" +
                "        <p style='margin: 0; color: #856404; font-size: 14px;'>" +
                "          <strong>⚠️ Important:</strong> For security reasons, please change your password immediately after your first login." +
                "        </p>" +
                "      </div>" +
                "      <div style='text-align: center; margin-bottom: 30px;'>" +
                "        <a href='http://localhost:8080/login' style='display: inline-block; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 15px 40px; text-decoration: none; border-radius: 5px; font-weight: bold; font-size: 16px;'>Login to Your Account</a>" +
                "      </div>" +
                "      <p style='font-size: 14px; color: #666; line-height: 1.6;'>" +
                "        If you have any questions or need assistance, please don't hesitate to contact our support team." +
                "      </p>" +
                "      <p style='font-size: 16px; color: #333; margin-top: 30px;'>Best regards,<br><strong>Tenant Management System Team</strong></p>" +
                "    </div>" +
                "  </div>" +
                "</div>" +
                getEmailFooter();
    }

    private String buildTenantCreatedNotificationTemplate(String tenantName, String tenantEmail) {
        return getEmailHeader() +
                "<div style='background-color: #f8f9fa; padding: 40px 20px;'>" +
                "  <div style='max-width: 600px; margin: 0 auto; background-color: white; border-radius: 10px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>" +
                "    <div style='background: linear-gradient(135deg, #28a745 0%, #20c997 100%); padding: 40px; text-align: center;'>" +
                "      <h1 style='color: white; margin: 0; font-size: 28px;'>New Tenant Added</h1>" +
                "    </div>" +
                "    <div style='padding: 40px;'>" +
                "      <p style='font-size: 16px; color: #333; margin-bottom: 20px;'>Hello Admin,</p>" +
                "      <p style='font-size: 16px; color: #333; line-height: 1.6; margin-bottom: 30px;'>" +
                "        A new tenant has been successfully added to the system." +
                "      </p>" +
                "      <div style='background-color: #f8f9fa; border-left: 4px solid #28a745; padding: 20px; margin-bottom: 30px; border-radius: 5px;'>" +
                "        <p style='margin: 0 0 10px 0; color: #666;'><strong style='color: #333;'>Tenant Name:</strong> " + tenantName + "</p>" +
                "        <p style='margin: 0; color: #666;'><strong style='color: #333;'>Email:</strong> " + tenantEmail + "</p>" +
                "        <p style='margin: 10px 0 0 0; color: #666;'><strong style='color: #333;'>Time:</strong> " + LocalDateTime.now().format(DATE_FORMATTER) + "</p>" +
                "      </div>" +
                "      <p style='font-size: 14px; color: #666;'>A welcome email with login credentials has been sent to the tenant.</p>" +
                "    </div>" +
                "  </div>" +
                "</div>" +
                getEmailFooter();
    }

    private String buildMaintenanceRequestTemplate(String tenantName, String description, String priority) {
        String priorityColor = priority.equalsIgnoreCase("HIGH") ? "#dc3545" :
                               priority.equalsIgnoreCase("MEDIUM") ? "#ffc107" : "#28a745";

        return getEmailHeader() +
                "<div style='background-color: #f8f9fa; padding: 40px 20px;'>" +
                "  <div style='max-width: 600px; margin: 0 auto; background-color: white; border-radius: 10px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>" +
                "    <div style='background: linear-gradient(135deg, #dc3545 0%, #c82333 100%); padding: 40px; text-align: center;'>" +
                "      <h1 style='color: white; margin: 0; font-size: 28px;'>New Maintenance Request</h1>" +
                "    </div>" +
                "    <div style='padding: 40px;'>" +
                "      <p style='font-size: 16px; color: #333; margin-bottom: 20px;'>Hello Admin,</p>" +
                "      <p style='font-size: 16px; color: #333; line-height: 1.6; margin-bottom: 30px;'>" +
                "        A new maintenance request has been submitted and requires your attention." +
                "      </p>" +
                "      <div style='background-color: #f8f9fa; border-left: 4px solid #dc3545; padding: 20px; margin-bottom: 30px; border-radius: 5px;'>" +
                "        <p style='margin: 0 0 10px 0; color: #666;'><strong style='color: #333;'>Submitted by:</strong> " + tenantName + "</p>" +
                "        <p style='margin: 0 0 10px 0; color: #666;'><strong style='color: #333;'>Description:</strong> " + description + "</p>" +
                "        <p style='margin: 0; color: #666;'><strong style='color: #333;'>Priority:</strong> <span style='background-color: " + priorityColor + "; color: white; padding: 3px 10px; border-radius: 3px; font-size: 12px;'>" + priority + "</span></p>" +
                "        <p style='margin: 10px 0 0 0; color: #666;'><strong style='color: #333;'>Time:</strong> " + LocalDateTime.now().format(DATE_FORMATTER) + "</p>" +
                "      </div>" +
                "      <div style='text-align: center;'>" +
                "        <a href='http://localhost:8080/maintenance' style='display: inline-block; background: linear-gradient(135deg, #dc3545 0%, #c82333 100%); color: white; padding: 15px 40px; text-decoration: none; border-radius: 5px; font-weight: bold; font-size: 16px;'>View Request</a>" +
                "      </div>" +
                "    </div>" +
                "  </div>" +
                "</div>" +
                getEmailFooter();
    }

    private String buildMaintenanceStatusUpdateTemplate(String tenantName, String description, String oldStatus, String newStatus) {
        return getEmailHeader() +
                "<div style='background-color: #f8f9fa; padding: 40px 20px;'>" +
                "  <div style='max-width: 600px; margin: 0 auto; background-color: white; border-radius: 10px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>" +
                "    <div style='background: linear-gradient(135deg, #17a2b8 0%, #138496 100%); padding: 40px; text-align: center;'>" +
                "      <h1 style='color: white; margin: 0; font-size: 28px;'>Maintenance Request Update</h1>" +
                "    </div>" +
                "    <div style='padding: 40px;'>" +
                "      <p style='font-size: 16px; color: #333; margin-bottom: 20px;'>Dear " + tenantName + ",</p>" +
                "      <p style='font-size: 16px; color: #333; line-height: 1.6; margin-bottom: 30px;'>" +
                "        Your maintenance request status has been updated." +
                "      </p>" +
                "      <div style='background-color: #f8f9fa; border-left: 4px solid #17a2b8; padding: 20px; margin-bottom: 30px; border-radius: 5px;'>" +
                "        <p style='margin: 0 0 10px 0; color: #666;'><strong style='color: #333;'>Description:</strong> " + description + "</p>" +
                "        <p style='margin: 0 0 10px 0; color: #666;'><strong style='color: #333;'>Previous Status:</strong> <span style='background-color: #6c757d; color: white; padding: 3px 10px; border-radius: 3px; font-size: 12px;'>" + oldStatus + "</span></p>" +
                "        <p style='margin: 0; color: #666;'><strong style='color: #333;'>New Status:</strong> <span style='background-color: #28a745; color: white; padding: 3px 10px; border-radius: 3px; font-size: 12px;'>" + newStatus + "</span></p>" +
                "      </div>" +
                "      <div style='text-align: center;'>" +
                "        <a href='http://localhost:8080/maintenance' style='display: inline-block; background: linear-gradient(135deg, #17a2b8 0%, #138496 100%); color: white; padding: 15px 40px; text-decoration: none; border-radius: 5px; font-weight: bold; font-size: 16px;'>View Details</a>" +
                "      </div>" +
                "    </div>" +
                "  </div>" +
                "</div>" +
                getEmailFooter();
    }

    private String buildPaymentConfirmationTemplate(String tenantName, Double amount, String paymentMethod, String transactionId) {
        return getEmailHeader() +
                "<div style='background-color: #f8f9fa; padding: 40px 20px;'>" +
                "  <div style='max-width: 600px; margin: 0 auto; background-color: white; border-radius: 10px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>" +
                "    <div style='background: linear-gradient(135deg, #28a745 0%, #20c997 100%); padding: 40px; text-align: center;'>" +
                "      <h1 style='color: white; margin: 0; font-size: 28px;'>✓ Payment Received</h1>" +
                "    </div>" +
                "    <div style='padding: 40px;'>" +
                "      <p style='font-size: 16px; color: #333; margin-bottom: 20px;'>Dear " + tenantName + ",</p>" +
                "      <p style='font-size: 16px; color: #333; line-height: 1.6; margin-bottom: 30px;'>" +
                "        Thank you! Your payment has been successfully processed." +
                "      </p>" +
                "      <div style='background-color: #d4edda; border-left: 4px solid #28a745; padding: 20px; margin-bottom: 30px; border-radius: 5px;'>" +
                "        <p style='margin: 0 0 10px 0; color: #155724;'><strong>Amount Paid:</strong> <span style='font-size: 24px; font-weight: bold;'>$" + String.format("%.2f", amount) + "</span></p>" +
                "        <p style='margin: 0 0 10px 0; color: #155724;'><strong>Payment Method:</strong> " + paymentMethod + "</p>" +
                "        <p style='margin: 0 0 10px 0; color: #155724;'><strong>Transaction ID:</strong> " + transactionId + "</p>" +
                "        <p style='margin: 0; color: #155724;'><strong>Date:</strong> " + LocalDateTime.now().format(DATE_FORMATTER) + "</p>" +
                "      </div>" +
                "      <p style='font-size: 14px; color: #666; line-height: 1.6;'>" +
                "        This is your official payment receipt. Please keep it for your records." +
                "      </p>" +
                "      <div style='text-align: center; margin-top: 30px;'>" +
                "        <a href='http://localhost:8080/payments' style='display: inline-block; background: linear-gradient(135deg, #28a745 0%, #20c997 100%); color: white; padding: 15px 40px; text-decoration: none; border-radius: 5px; font-weight: bold; font-size: 16px;'>View Payment History</a>" +
                "      </div>" +
                "    </div>" +
                "  </div>" +
                "</div>" +
                getEmailFooter();
    }

    private String buildPaymentReminderTemplate(String tenantName, Double amount, String dueDate) {
        return getEmailHeader() +
                "<div style='background-color: #f8f9fa; padding: 40px 20px;'>" +
                "  <div style='max-width: 600px; margin: 0 auto; background-color: white; border-radius: 10px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>" +
                "    <div style='background: linear-gradient(135deg, #ffc107 0%, #ff9800 100%); padding: 40px; text-align: center;'>" +
                "      <h1 style='color: white; margin: 0; font-size: 28px;'>⏰ Payment Reminder</h1>" +
                "    </div>" +
                "    <div style='padding: 40px;'>" +
                "      <p style='font-size: 16px; color: #333; margin-bottom: 20px;'>Dear " + tenantName + ",</p>" +
                "      <p style='font-size: 16px; color: #333; line-height: 1.6; margin-bottom: 30px;'>" +
                "        This is a friendly reminder that your rent payment is due soon." +
                "      </p>" +
                "      <div style='background-color: #fff3cd; border-left: 4px solid #ffc107; padding: 20px; margin-bottom: 30px; border-radius: 5px;'>" +
                "        <p style='margin: 0 0 10px 0; color: #856404;'><strong>Amount Due:</strong> <span style='font-size: 24px; font-weight: bold;'>$" + String.format("%.2f", amount) + "</span></p>" +
                "        <p style='margin: 0; color: #856404;'><strong>Due Date:</strong> " + dueDate + "</p>" +
                "      </div>" +
                "      <p style='font-size: 14px; color: #666; line-height: 1.6;'>" +
                "        Please ensure timely payment to avoid any late fees. You can make your payment through the tenant portal." +
                "      </p>" +
                "      <div style='text-align: center; margin-top: 30px;'>" +
                "        <a href='http://localhost:8080/payments' style='display: inline-block; background: linear-gradient(135deg, #ffc107 0%, #ff9800 100%); color: white; padding: 15px 40px; text-decoration: none; border-radius: 5px; font-weight: bold; font-size: 16px;'>Pay Now</a>" +
                "      </div>" +
                "    </div>" +
                "  </div>" +
                "</div>" +
                getEmailFooter();
    }

    private String buildPaymentReminderWithLinkTemplate(String tenantName, Double amount, String dueDate, String paymentLink) {
        return getEmailHeader() +
                "<div style='background-color: #f8f9fa; padding: 40px 20px;'>" +
                "  <div style='max-width: 600px; margin: 0 auto; background-color: white; border-radius: 10px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>" +
                "    <div style='background: linear-gradient(135deg, #ffc107 0%, #ff9800 100%); padding: 40px; text-align: center;'>" +
                "      <h1 style='color: white; margin: 0; font-size: 28px;'>⏰ Payment Reminder</h1>" +
                "    </div>" +
                "    <div style='padding: 40px;'>" +
                "      <p style='font-size: 16px; color: #333; margin-bottom: 20px;'>Dear " + tenantName + ",</p>" +
                "      <p style='font-size: 16px; color: #333; line-height: 1.6; margin-bottom: 30px;'>" +
                "        This is a friendly reminder that your rent payment is due soon. Pay securely online using the button below." +
                "      </p>" +
                "      <div style='background-color: #fff3cd; border-left: 4px solid #ffc107; padding: 20px; margin-bottom: 30px; border-radius: 5px;'>" +
                "        <p style='margin: 0 0 10px 0; color: #856404;'><strong>Amount Due:</strong> <span style='font-size: 24px; font-weight: bold;'>$" + String.format("%.2f", amount) + "</span></p>" +
                "        <p style='margin: 0; color: #856404;'><strong>Due Date:</strong> " + dueDate + "</p>" +
                "      </div>" +
                "      <div style='background-color: #e7f3ff; border: 1px solid #2196F3; padding: 15px; margin-bottom: 30px; border-radius: 5px;'>" +
                "        <p style='margin: 0; color: #0d47a1; font-size: 14px;'>" +
                "          <strong>💳 Secure Online Payment:</strong> Click the button below to pay your rent instantly using your credit or debit card." +
                "        </p>" +
                "      </div>" +
                "      <div style='text-align: center; margin-bottom: 20px;'>" +
                "        <a href='" + paymentLink + "' style='display: inline-block; background: linear-gradient(135deg, #2196F3 0%, #1976D2 100%); color: white; padding: 15px 40px; text-decoration: none; border-radius: 5px; font-weight: bold; font-size: 18px; box-shadow: 0 4px 6px rgba(33, 150, 243, 0.3);'>💳 Pay Now with Stripe</a>" +
                "      </div>" +
                "      <div style='text-align: center; margin-bottom: 30px;'>" +
                "        <a href='http://localhost:8080/payments' style='display: inline-block; background: linear-gradient(135deg, #ffc107 0%, #ff9800 100%); color: white; padding: 12px 30px; text-decoration: none; border-radius: 5px; font-weight: bold; font-size: 14px;'>View Payment Portal</a>" +
                "      </div>" +
                "      <p style='font-size: 14px; color: #666; line-height: 1.6;'>" +
                "        Please ensure timely payment to avoid any late fees. Your payment is processed securely through Stripe." +
                "      </p>" +
                "    </div>" +
                "  </div>" +
                "</div>" +
                getEmailFooter();
    }

    private String buildLeaseExpiryReminderTemplate(String tenantName, String expiryDate) {
        return getEmailHeader() +
                "<div style='background-color: #f8f9fa; padding: 40px 20px;'>" +
                "  <div style='max-width: 600px; margin: 0 auto; background-color: white; border-radius: 10px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>" +
                "    <div style='background: linear-gradient(135deg, #6f42c1 0%, #5a32a3 100%); padding: 40px; text-align: center;'>" +
                "      <h1 style='color: white; margin: 0; font-size: 28px;'>📋 Lease Expiry Notice</h1>" +
                "    </div>" +
                "    <div style='padding: 40px;'>" +
                "      <p style='font-size: 16px; color: #333; margin-bottom: 20px;'>Dear " + tenantName + ",</p>" +
                "      <p style='font-size: 16px; color: #333; line-height: 1.6; margin-bottom: 30px;'>" +
                "        We would like to inform you that your lease agreement is approaching its expiry date." +
                "      </p>" +
                "      <div style='background-color: #e7d9f7; border-left: 4px solid #6f42c1; padding: 20px; margin-bottom: 30px; border-radius: 5px;'>" +
                "        <p style='margin: 0; color: #4a1f7a;'><strong>Lease Expiry Date:</strong> <span style='font-size: 20px; font-weight: bold;'>" + expiryDate + "</span></p>" +
                "      </div>" +
                "      <p style='font-size: 14px; color: #666; line-height: 1.6;'>" +
                "        Please contact the property management office to discuss lease renewal options or move-out procedures." +
                "      </p>" +
                "    </div>" +
                "  </div>" +
                "</div>" +
                getEmailFooter();
    }

    private String buildPropertyAssignmentTemplate(String tenantName, String propertyName, String address) {
        return getEmailHeader() +
                "<div style='background-color: #f8f9fa; padding: 40px 20px;'>" +
                "  <div style='max-width: 600px; margin: 0 auto; background-color: white; border-radius: 10px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.1);'>" +
                "    <div style='background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 40px; text-align: center;'>" +
                "      <h1 style='color: white; margin: 0; font-size: 28px;'>🏠 Property Assignment</h1>" +
                "    </div>" +
                "    <div style='padding: 40px;'>" +
                "      <p style='font-size: 16px; color: #333; margin-bottom: 20px;'>Dear " + tenantName + ",</p>" +
                "      <p style='font-size: 16px; color: #333; line-height: 1.6; margin-bottom: 30px;'>" +
                "        Congratulations! A property has been assigned to you." +
                "      </p>" +
                "      <div style='background-color: #f8f9fa; border-left: 4px solid #667eea; padding: 20px; margin-bottom: 30px; border-radius: 5px;'>" +
                "        <p style='margin: 0 0 10px 0; color: #666;'><strong style='color: #333;'>Property Name:</strong> " + propertyName + "</p>" +
                "        <p style='margin: 0; color: #666;'><strong style='color: #333;'>Address:</strong> " + address + "</p>" +
                "      </div>" +
                "      <p style='font-size: 14px; color: #666; line-height: 1.6;'>" +
                "        You can now access property details and manage your tenancy through the portal." +
                "      </p>" +
                "      <div style='text-align: center; margin-top: 30px;'>" +
                "        <a href='http://localhost:8080/dashboard' style='display: inline-block; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 15px 40px; text-decoration: none; border-radius: 5px; font-weight: bold; font-size: 16px;'>View Dashboard</a>" +
                "      </div>" +
                "    </div>" +
                "  </div>" +
                "</div>" +
                getEmailFooter();
    }

    private String getEmailHeader() {
        return "<!DOCTYPE html>" +
                "<html lang='en'>" +
                "<head>" +
                "  <meta charset='UTF-8'>" +
                "  <meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "  <title>Tenant Management System</title>" +
                "</head>" +
                "<body style='margin: 0; padding: 0; font-family: Arial, sans-serif; background-color: #f8f9fa;'>";
    }

    private String getEmailFooter() {
        return "  <div style='max-width: 600px; margin: 20px auto; text-align: center; padding: 20px;'>" +
                "    <p style='color: #6c757d; font-size: 12px; margin: 0 0 10px 0;'>This is an automated email from Tenant Management System</p>" +
                "    <p style='color: #6c757d; font-size: 12px; margin: 0;'>&copy; 2025 Tenant Management System. All rights reserved.</p>" +
                "  </div>" +
                "</body>" +
                "</html>";
    }
}

