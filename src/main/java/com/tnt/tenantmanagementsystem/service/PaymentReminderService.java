package com.tnt.tenantmanagementsystem.service;

import com.tnt.tenantmanagementsystem.entity.Payment;
import com.tnt.tenantmanagementsystem.entity.PaymentStatus;
import com.tnt.tenantmanagementsystem.entity.Tenant;
import com.tnt.tenantmanagementsystem.repository.PaymentRepository;
import com.tnt.tenantmanagementsystem.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentReminderService {

    private final TenantRepository tenantRepository;
    private final PaymentRepository paymentRepository;
    private final EmailService emailService;
    private final StripeService stripeService;

    /**
     * Runs daily at 9:00 AM to send payment reminders
     */
    @Scheduled(cron = "0 0 9 * * *")
    public void sendDailyPaymentReminders() {
        log.info("Starting daily payment reminder job");

        List<Tenant> activeTenants = tenantRepository.findAll();
        LocalDate today = LocalDate.now();

        for (Tenant tenant : activeTenants) {
            try {
                // Check if tenant has rent set
                if (tenant.getMonthlyRent() == null || tenant.getMonthlyRent() <= 0) {
                    continue;
                }

                // Get move-in date to calculate payment due date
                LocalDate moveInDate = tenant.getMoveInDate();
                if (moveInDate == null) {
                    continue;
                }

                // Calculate next payment due date based on move-in day
                int dueDay = moveInDate.getDayOfMonth();
                LocalDate nextDueDate = LocalDate.of(today.getYear(), today.getMonth(),
                    Math.min(dueDay, today.lengthOfMonth()));

                // If due day has passed this month, set for next month
                if (today.getDayOfMonth() > dueDay) {
                    nextDueDate = nextDueDate.plusMonths(1);
                    nextDueDate = LocalDate.of(nextDueDate.getYear(), nextDueDate.getMonth(),
                        Math.min(dueDay, nextDueDate.lengthOfMonth()));
                }

                // Send reminder 7 days before, 3 days before, and on due date
                long daysUntilDue = today.until(nextDueDate).getDays();

                if (daysUntilDue == 7 || daysUntilDue == 3 || daysUntilDue == 0) {
                    // Check if payment already exists for this period
                    boolean paymentExists = paymentRepository.existsByTenantAndDueDateAndStatus(
                        tenant, nextDueDate, PaymentStatus.PAID);

                    if (!paymentExists) {
                        sendPaymentReminder(tenant, nextDueDate);
                    }
                }

            } catch (Exception e) {
                log.error("Error sending payment reminder for tenant: {}", tenant.getId(), e);
            }
        }

        log.info("Completed daily payment reminder job");
    }

    /**
     * Send payment reminder email with Stripe payment link
     */
    private void sendPaymentReminder(Tenant tenant, LocalDate dueDate) {
        try {
            // Generate Stripe payment link
            String paymentLink = generateStripePaymentLink(tenant);

            // Send email with payment link
            emailService.sendPaymentReminderWithLink(
                tenant.getEmail(),
                tenant.getFirstName() + " " + tenant.getLastName(),
                tenant.getMonthlyRent(),
                dueDate.toString(),
                paymentLink
            );

            log.info("Payment reminder sent to tenant: {} for due date: {}",
                tenant.getEmail(), dueDate);

        } catch (Exception e) {
            log.error("Failed to send payment reminder for tenant: {}", tenant.getId(), e);
        }
    }

    /**
     * Generate Stripe payment link for tenant
     */
    private String generateStripePaymentLink(Tenant tenant) {
        try {
            // Create a payment link using Stripe
            String paymentLink = stripeService.createPaymentLink(
                tenant.getId(),
                tenant.getMonthlyRent(),
                "Monthly Rent Payment - " + tenant.getFirstName() + " " + tenant.getLastName()
            );
            return paymentLink;
        } catch (Exception e) {
            log.error("Failed to generate Stripe payment link for tenant: {}", tenant.getId(), e);
            // Fallback to manual payment page
            return "http://localhost:8080/payments/pay/" + tenant.getId();
        }
    }

    /**
     * Manual trigger for sending reminder to specific tenant
     */
    public void sendManualReminder(Long tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
            .orElseThrow(() -> new RuntimeException("Tenant not found"));

        LocalDate moveInDate = tenant.getMoveInDate();
        if (moveInDate == null) {
            throw new RuntimeException("Move-in date not set for tenant");
        }

        LocalDate today = LocalDate.now();
        int dueDay = moveInDate.getDayOfMonth();
        LocalDate nextDueDate = LocalDate.of(today.getYear(), today.getMonth(),
            Math.min(dueDay, today.lengthOfMonth()));

        if (today.getDayOfMonth() > dueDay) {
            nextDueDate = nextDueDate.plusMonths(1);
        }

        sendPaymentReminder(tenant, nextDueDate);
    }
}

