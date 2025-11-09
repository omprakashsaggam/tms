package com.tnt.tenantmanagementsystem.repository;

import com.tnt.tenantmanagementsystem.entity.Payment;
import com.tnt.tenantmanagementsystem.entity.PaymentStatus;
import com.tnt.tenantmanagementsystem.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByTenantId(Long tenantId);
    List<Payment> findByTenant(Tenant tenant);
    List<Payment> findByStatus(PaymentStatus status);
    boolean existsByTenantAndDueDateAndStatus(Tenant tenant, LocalDate dueDate, PaymentStatus status);
}

