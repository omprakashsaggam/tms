package com.tnt.tenantmanagementsystem.service;

import com.tnt.tenantmanagementsystem.dto.PaymentDto;
import com.tnt.tenantmanagementsystem.entity.Payment;
import com.tnt.tenantmanagementsystem.entity.PaymentStatus;
import com.tnt.tenantmanagementsystem.entity.Tenant;
import com.tnt.tenantmanagementsystem.repository.PaymentRepository;
import com.tnt.tenantmanagementsystem.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final TenantRepository tenantRepository;
    private final EmailService emailService;

    @Transactional
    public PaymentDto createPayment(PaymentDto dto) {
        Tenant tenant = tenantRepository.findById(dto.getTenantId())
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        Payment payment = Payment.builder()
                .tenant(tenant)
                .amount(dto.getAmount())
                .paymentDate(dto.getPaymentDate())
                .dueDate(dto.getDueDate())
                .status(dto.getStatus())
                .paymentMethod(dto.getPaymentMethod())
                .transactionId(dto.getTransactionId())
                .notes(dto.getNotes())
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // Send payment confirmation email if payment is completed
        if (dto.getStatus() == PaymentStatus.PAID) {
            try {
                emailService.sendPaymentConfirmationEmail(
                    tenant.getEmail(),
                    tenant.getFirstName() + " " + tenant.getLastName(),
                    dto.getAmount(),
                    dto.getPaymentMethod().name(),
                    dto.getTransactionId() != null ? dto.getTransactionId() : "N/A"
                );
                log.info("Payment confirmation email sent to: {}", tenant.getEmail());
            } catch (Exception e) {
                log.error("Failed to send payment confirmation email", e);
            }
        }

        return mapEntityToDto(savedPayment);
    }

    @Transactional
    public PaymentDto updatePayment(Long id, PaymentDto dto) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        PaymentStatus oldStatus = payment.getStatus();

        payment.setAmount(dto.getAmount());
        payment.setPaymentDate(dto.getPaymentDate());
        payment.setDueDate(dto.getDueDate());
        payment.setStatus(dto.getStatus());
        payment.setPaymentMethod(dto.getPaymentMethod());
        payment.setTransactionId(dto.getTransactionId());
        payment.setNotes(dto.getNotes());

        Payment updatedPayment = paymentRepository.save(payment);

        // Send payment confirmation email if status changed to PAID
        if (oldStatus != PaymentStatus.PAID && dto.getStatus() == PaymentStatus.PAID) {
            try {
                Tenant tenant = payment.getTenant();
                emailService.sendPaymentConfirmationEmail(
                    tenant.getEmail(),
                    tenant.getFirstName() + " " + tenant.getLastName(),
                    dto.getAmount(),
                    dto.getPaymentMethod().name(),
                    dto.getTransactionId() != null ? dto.getTransactionId() : "N/A"
                );
                log.info("Payment confirmation email sent to: {}", tenant.getEmail());
            } catch (Exception e) {
                log.error("Failed to send payment confirmation email", e);
            }
        }

        return mapEntityToDto(updatedPayment);
    }

    public PaymentDto getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        return mapEntityToDto(payment);
    }

    public List<PaymentDto> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    public List<PaymentDto> getPaymentsByTenant(Long tenantId) {
        return paymentRepository.findByTenantId(tenantId).stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    public List<PaymentDto> getPaymentsByStatus(PaymentStatus status) {
        return paymentRepository.findByStatus(status).stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deletePayment(Long id) {
        if (!paymentRepository.existsById(id)) {
            throw new RuntimeException("Payment not found");
        }
        paymentRepository.deleteById(id);
    }

    private PaymentDto mapEntityToDto(Payment payment) {
        PaymentDto dto = new PaymentDto();
        dto.setId(payment.getId());
        dto.setTenantId(payment.getTenant().getId());
        dto.setTenantName(payment.getTenant().getFirstName() + " " + payment.getTenant().getLastName());

        // Add tenant contact information for invoices
        if (payment.getTenant().getUser() != null) {
            dto.setTenantEmail(payment.getTenant().getUser().getEmail());
            dto.setTenantPhone(payment.getTenant().getUser().getPhoneNumber());

            // Build tenant address from user details
            StringBuilder address = new StringBuilder();
            if (payment.getTenant().getUser().getAddress() != null) {
                address.append(payment.getTenant().getUser().getAddress());
            }
            if (payment.getTenant().getUser().getCity() != null) {
                if (address.length() > 0) address.append(", ");
                address.append(payment.getTenant().getUser().getCity());
            }
            if (payment.getTenant().getUser().getPostalCode() != null) {
                if (address.length() > 0) address.append(" ");
                address.append(payment.getTenant().getUser().getPostalCode());
            }
            dto.setTenantAddress(address.toString());
        }

        // Add property information for invoices
        if (payment.getTenant().getProperty() != null) {
            dto.setPropertyId(payment.getTenant().getProperty().getId());
            dto.setPropertyName(payment.getTenant().getProperty().getPropertyName());
            dto.setPropertyAddress(payment.getTenant().getProperty().getAddress());
        }

        dto.setAmount(payment.getAmount());
        dto.setPaymentDate(payment.getPaymentDate());
        dto.setDueDate(payment.getDueDate());
        dto.setStatus(payment.getStatus());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setTransactionId(payment.getTransactionId());
        dto.setNotes(payment.getNotes());
        return dto;
    }

    public List<PaymentDto> getPaymentsByTenantId(Long tenantId) {
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        return paymentRepository.findByTenant(tenant).stream()
                .map(this::mapEntityToDto)
                .collect(Collectors.toList());
    }
}

