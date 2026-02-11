package com.example.itsm.config;

import com.example.itsm.model.*;
import com.example.itsm.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        // Only run if the database is empty
        if (userRepository.count() == 0) {

            //  Create/Find the Role Entity
            Role directorRole = roleRepository.findByName(UserRole.DIRECTOR)
                    .orElseGet(() -> roleRepository.save(new Role(UserRole.DIRECTOR)));

            // Create/Find the Department Entity
            Department adminDept = departmentRepository.findByName("Administration")
                    .orElseGet(() -> departmentRepository.save(new Department("Administration")));

            //  Create Employment Details
            EmploymentDetails details = new EmploymentDetails();
            details.setEmploymentType("FULL_TIME");
            details.setExpiryDate(null);

            //  Create the User
            User director = new User();
            director.setFirstName("Admin");
            director.setLastName("Director");
            director.setEmail("director@company.com");
            director.setPassword(passwordEncoder.encode("director123"));

            //  Link the Entities
            director.setRole(directorRole);
            director.setDepartment(adminDept);
            director.setEmploymentDetails(details);

            director.setActive(true);
            director.setCreatedAt(LocalDateTime.now());

            userRepository.save(director);
            System.out.println("✅ Data Initializer: Admin Director created successfully.");
        }
    }
}