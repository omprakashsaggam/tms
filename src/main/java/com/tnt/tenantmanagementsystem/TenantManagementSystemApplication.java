package com.tnt.tenantmanagementsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TenantManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(TenantManagementSystemApplication.class, args);
    }

}
