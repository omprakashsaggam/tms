
package com.tnt.tenantmanagementsystem.repository;

import com.tnt.tenantmanagementsystem.entity.Property;
import com.tnt.tenantmanagementsystem.entity.PropertyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    List<Property> findByStatus(PropertyStatus status);
    List<Property> findByCity(String city);
}
