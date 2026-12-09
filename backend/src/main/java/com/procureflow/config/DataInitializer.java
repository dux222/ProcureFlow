package com.procureflow.config;

import com.procureflow.model.AppUser;
import com.procureflow.model.Role;
import com.procureflow.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedUsers(UserRepository users, PasswordEncoder encoder) {
        return args -> {
            createIfMissing(users, encoder, "ProcureFlow Admin", "admin@procureflow.com", Role.ADMIN);
            createIfMissing(users, encoder, "Department Manager", "manager@procureflow.com", Role.MANAGER);
            createIfMissing(users, encoder, "Finance Officer", "finance@procureflow.com", Role.FINANCE);
            createIfMissing(users, encoder, "Procurement Officer", "procurement@procureflow.com", Role.PROCUREMENT);
            createIfMissing(users, encoder, "Demo Employee", "employee@procureflow.com", Role.EMPLOYEE);
        };
    }

    private void createIfMissing(UserRepository users, PasswordEncoder encoder, String name, String email, Role role) {
        if (!users.existsByEmail(email)) {
            AppUser user = new AppUser();
            user.setName(name);
            user.setEmail(email);
            user.setPassword(encoder.encode("Demo@12345"));
            user.setRole(role);
            users.save(user);
        }
    }
}
