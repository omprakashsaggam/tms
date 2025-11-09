package com.tnt.tenantmanagementsystem.repository;

import com.tnt.tenantmanagementsystem.entity.Tenant;
import com.tnt.tenantmanagementsystem.entity.TenantStatus;
import com.tnt.tenantmanagementsystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, Long> {
    Optional<Tenant> findByEmail(String email);
    Optional<Tenant> findByUser(User user);
    List<Tenant> findByStatus(TenantStatus status);
    List<Tenant> findByPropertyId(Long propertyId);
}

