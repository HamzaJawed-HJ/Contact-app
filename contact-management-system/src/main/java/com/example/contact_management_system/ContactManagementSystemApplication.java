package com.example.contact_management_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class ContactManagementSystemApplication {

    private static final Logger logger = LoggerFactory.getLogger(ContactManagementSystemApplication.class);

    public static void main(String[] args) {
        logger.info("Starting Contact Management Application...");
        SpringApplication.run(ContactManagementSystemApplication.class, args);
        logger.info("Contact Management Application started successfully!");
    }

}
