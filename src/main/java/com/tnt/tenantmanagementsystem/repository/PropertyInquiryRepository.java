package com.tnt.tenantmanagementsystem.repository;

import com.tnt.tenantmanagementsystem.entity.InquiryStatus;
import com.tnt.tenantmanagementsystem.entity.PropertyInquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyInquiryRepository extends JpaRepository<PropertyInquiry, Long> {
    List<PropertyInquiry> findByStatus(InquiryStatus status);
    List<PropertyInquiry> findByPropertyId(Long propertyId);
    List<PropertyInquiry> findByOrderByInquiryDateDesc();
}

