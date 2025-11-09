package com.tnt.tenantmanagementsystem.repository;

import com.tnt.tenantmanagementsystem.entity.MaintenanceRequest;
import com.tnt.tenantmanagementsystem.entity.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long> {
    List<MaintenanceRequest> findByTenantId(Long tenantId);
    List<MaintenanceRequest> findByPropertyId(Long propertyId);
    List<MaintenanceRequest> findByStatus(RequestStatus status);
}

