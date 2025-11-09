package com.tnt.tenantmanagementsystem.config;

import com.tnt.tenantmanagementsystem.entity.*;
import com.tnt.tenantmanagementsystem.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final TenantRepository tenantRepository;
    private final PaymentRepository paymentRepository;
    private final MaintenanceRequestRepository maintenanceRequestRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Check if data already exists
        if (userRepository.count() > 0) {
            return;
        }

        // Create Admin User
        Set<Role> adminRoles = new HashSet<>();
        adminRoles.add(Role.ROLE_ADMIN);
        User admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .email("admin@tenant.com")
                .fullName("Admin User")
                .phoneNumber("123-456-7890")
                .roles(adminRoles)
                .enabled(true)
                .build();
        userRepository.save(admin);

        // Create Manager User
        Set<Role> managerRoles = new HashSet<>();
        managerRoles.add(Role.ROLE_MANAGER);
        User manager = User.builder()
                .username("manager")
                .password(passwordEncoder.encode("manager123"))
                .email("manager@tenant.com")
                .fullName("Manager User")
                .phoneNumber("123-456-7891")
                .roles(managerRoles)
                .enabled(true)
                .build();
        userRepository.save(manager);

        // Create Tenant User
        Set<Role> tenantRoles = new HashSet<>();
        tenantRoles.add(Role.ROLE_TENANT);
        User tenantUser = User.builder()
                .username("tenant")
                .password(passwordEncoder.encode("tenant123"))
                .email("tenant@example.com")
                .fullName("Tenant User")
                .phoneNumber("123-456-7892")
                .roles(tenantRoles)
                .enabled(true)
                .build();
        userRepository.save(tenantUser);

        // Create Properties
        Property property1 = Property.builder()
                .propertyName("Sunset Apartments")
                .address("123 Main Street")
                .city("New York")
                .state("NY")
                .zipCode("10001")
                .propertyType(PropertyType.APARTMENT)
                .numberOfRooms(3)
                .area(1200.0)
                .rentAmount(2500.0)
                .status(PropertyStatus.AVAILABLE)
                .build();
        propertyRepository.save(property1);

        Property property2 = Property.builder()
                .propertyName("Green Valley House")
                .address("456 Oak Avenue")
                .city("Los Angeles")
                .state("CA")
                .zipCode("90001")
                .propertyType(PropertyType.HOUSE)
                .numberOfRooms(4)
                .area(2000.0)
                .rentAmount(3500.0)
                .status(PropertyStatus.OCCUPIED)
                .build();
        propertyRepository.save(property2);

        Property property3 = Property.builder()
                .propertyName("Downtown Studio")
                .address("789 City Center")
                .city("Chicago")
                .state("IL")
                .zipCode("60601")
                .propertyType(PropertyType.STUDIO)
                .numberOfRooms(1)
                .area(600.0)
                .rentAmount(1500.0)
                .status(PropertyStatus.AVAILABLE)
                .build();
        propertyRepository.save(property3);

        // Create Tenants
        Tenant tenant1 = Tenant.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@email.com")
                .phoneNumber("555-0101")
                .idProof("DL123456")
                .property(property2)
                .moveInDate(LocalDate.now().minusMonths(6))
                .status(TenantStatus.ACTIVE)
                .depositAmount(3500.0)
                .monthlyRent(3500.0)
                .build();
        tenantRepository.save(tenant1);

        Tenant tenant2 = Tenant.builder()
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@email.com")
                .phoneNumber("555-0102")
                .idProof("DL789012")
                .property(property1)
                .moveInDate(LocalDate.now().minusMonths(3))
                .status(TenantStatus.ACTIVE)
                .depositAmount(2500.0)
                .monthlyRent(2500.0)
                .build();
        tenantRepository.save(tenant2);

        // Create Payments
        Payment payment1 = Payment.builder()
                .tenant(tenant1)
                .amount(3500.0)
                .paymentDate(LocalDate.now().minusDays(5))
                .dueDate(LocalDate.now().withDayOfMonth(1))
                .status(PaymentStatus.PAID)
                .paymentMethod(PaymentMethod.BANK_TRANSFER)
                .transactionId("TXN001")
                .notes("November rent payment")
                .build();
        paymentRepository.save(payment1);

        Payment payment2 = Payment.builder()
                .tenant(tenant2)
                .amount(2500.0)
                .paymentDate(null)
                .dueDate(LocalDate.now().withDayOfMonth(1))
                .status(PaymentStatus.PENDING)
                .paymentMethod(null)
                .transactionId(null)
                .notes("November rent payment - pending")
                .build();
        paymentRepository.save(payment2);

        // Create Maintenance Requests
        MaintenanceRequest request1 = MaintenanceRequest.builder()
                .tenant(tenant1)
                .property(property2)
                .title("Leaking Faucet")
                .description("The kitchen faucet is leaking and needs repair")
                .priority(Priority.MEDIUM)
                .status(RequestStatus.OPEN)
                .build();
        maintenanceRequestRepository.save(request1);

        MaintenanceRequest request2 = MaintenanceRequest.builder()
                .tenant(tenant2)
                .property(property1)
                .title("AC Not Working")
                .description("Air conditioning unit is not cooling properly")
                .priority(Priority.HIGH)
                .status(RequestStatus.IN_PROGRESS)
                .build();
        maintenanceRequestRepository.save(request2);

        System.out.println("=== Data Initialization Complete ===");
        System.out.println("Admin - username: admin, password: admin123");
        System.out.println("Manager - username: manager, password: manager123");
        System.out.println("Tenant - username: tenant, password: tenant123");
    }
}

