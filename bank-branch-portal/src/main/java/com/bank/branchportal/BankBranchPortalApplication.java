package com.bank.branchportal;

import com.bank.branchportal.dto.UserDTO;
import com.bank.branchportal.entity.Role;
import com.bank.branchportal.entity.User;
import com.bank.branchportal.repository.RoleRepository;
import com.bank.branchportal.repository.UserRepository;
import com.bank.branchportal.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@SpringBootApplication
public class BankBranchPortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankBranchPortalApplication.class, args);
    }

    @RequiredArgsConstructor
    @org.springframework.stereotype.Component
    public static class DataInitializer implements CommandLineRunner {

        private final UserService userService;
        private final RoleRepository roleRepository;
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;

        @Override
        @Transactional
        public void run(String... args) throws Exception {
            System.out.println("DataInitializer running...");
            // Create default role if not exists
            Role adminRole = roleRepository.findByName("ADMIN")
                    .orElseGet(() -> {
                        Role role = new Role();
                        role.setName("ADMIN");
                        role.setDescription("Administrator role");
                        return roleRepository.save(role);
                    });
    
            // Create default admin users as per RBI and PCI guidelines
            if (userService.getUserByUsername("superadmin").isEmpty()) {
                System.out.println("Creating superadmin user...");
                UserDTO superAdmin = new UserDTO();
                superAdmin.setUsername("superadmin");
                superAdmin.setEmail("superadmin@bank.com");
                superAdmin.setFirstName("Super");
                superAdmin.setLastName("Administrator");
                superAdmin.setPhone("1234567890");
                superAdmin.setIsActive(true);
                superAdmin.setIsLocked(false);
                superAdmin.setMfaEnabled(false);

                userService.createUser(superAdmin, "admin", Set.of(adminRole));
                System.out.println("Superadmin user created.");
            } else {
                System.out.println("Superadmin user already exists. Updating password and unlocking...");
                User user = userRepository.findByUsername("superadmin").get();
                user.setPasswordHash(passwordEncoder.encode("admin"));
                user.setIsLocked(false);
                user.resetFailedLoginAttempts();
                userRepository.save(user);
                System.out.println("Superadmin password updated and unlocked.");
            }

            if (userService.getUserByUsername("orgadmin").isEmpty()) {
                UserDTO orgAdmin = new UserDTO();
                orgAdmin.setUsername("orgadmin");
                orgAdmin.setEmail("orgadmin@bank.com");
                orgAdmin.setFirstName("Organization");
                orgAdmin.setLastName("Administrator");
                orgAdmin.setPhone("1234567891");
                orgAdmin.setIsActive(true);
                orgAdmin.setIsLocked(false);
                orgAdmin.setMfaEnabled(false);

                userService.createUser(orgAdmin, "admin", Set.of(adminRole));
            }

            if (userService.getUserByUsername("branchadmin").isEmpty()) {
                UserDTO branchAdmin = new UserDTO();
                branchAdmin.setUsername("branchadmin");
                branchAdmin.setEmail("branchadmin@bank.com");
                branchAdmin.setFirstName("Branch");
                branchAdmin.setLastName("Administrator");
                branchAdmin.setPhone("1234567892");
                branchAdmin.setIsActive(true);
                branchAdmin.setIsLocked(false);
                branchAdmin.setMfaEnabled(false);

                userService.createUser(branchAdmin, "admin", Set.of(adminRole));
            }

            if (userService.getUserByUsername("productadmin").isEmpty()) {
                UserDTO productAdmin = new UserDTO();
                productAdmin.setUsername("productadmin");
                productAdmin.setEmail("productadmin@bank.com");
                productAdmin.setFirstName("Product");
                productAdmin.setLastName("Administrator");
                productAdmin.setPhone("1234567893");
                productAdmin.setIsActive(true);
                productAdmin.setIsLocked(false);
                productAdmin.setMfaEnabled(false);

                userService.createUser(productAdmin, "admin", Set.of(adminRole));
            }
        }
    }
}