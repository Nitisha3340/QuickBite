
package com.quickbite.authservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.quickbite.authservice.entity.ApprovalStatus;
import com.quickbite.authservice.entity.Role;
import com.quickbite.authservice.entity.User;
import com.quickbite.authservice.repository.UserRepository;

@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_LOGIN_EMAIL:admin@quickbite.io}")
    private String adminEmail;

    @Value("${ADMIN_LOGIN_PASSWORD}")
    private String adminPassword;

    public AdminSeeder(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        userRepository.findByEmail(adminEmail).ifPresentOrElse(
            existing -> {
                if (existing.getRole() != Role.ADMIN) {
                    throw new IllegalStateException(
                        "Configured admin email already belongs to a non-admin user.");
                }
            },
            () -> {
                User admin = new User(
                    adminEmail,
                    passwordEncoder.encode(adminPassword),
                    Role.ADMIN
                );

                admin.setFullName("QuickBite Administrator");
                admin.setApprovalStatus(ApprovalStatus.APPROVED);
                admin.setActive(true);
                admin.setAvailable(true);

                userRepository.save(admin);

                System.out.println("QuickBite admin account created successfully.");
            }
        );
    }
}
