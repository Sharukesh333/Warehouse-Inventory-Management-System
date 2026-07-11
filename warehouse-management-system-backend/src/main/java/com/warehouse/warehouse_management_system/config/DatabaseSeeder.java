package com.warehouse.warehouse_management_system.config;

import com.warehouse.warehouse_management_system.enums.RoleType;
import com.warehouse.warehouse_management_system.enums.UserStatus;
import com.warehouse.warehouse_management_system.model.Role;
import com.warehouse.warehouse_management_system.model.User;
import com.warehouse.warehouse_management_system.repository.RoleRepository;
import com.warehouse.warehouse_management_system.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
public class DatabaseSeeder {

    @Bean
    public CommandLineRunner initDatabase(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // Seed roles
            if (roleRepository.findByName(RoleType.ADMIN).isEmpty()) {
                Role adminRole = new Role();
                adminRole.setName(RoleType.ADMIN);
                roleRepository.save(adminRole);
            }
            if (roleRepository.findByName(RoleType.OPERATOR).isEmpty()) {
                Role operatorRole = new Role();
                operatorRole.setName(RoleType.OPERATOR);
                roleRepository.save(operatorRole);
            }

            // Seed admin user
            if (!userRepository.existsByUsername("admin")) {
                Role adminRole = roleRepository.findByName(RoleType.ADMIN).get();
                User adminUser = new User();
                adminUser.setUsername("admin");
                adminUser.setPassword(passwordEncoder.encode("admin123"));
                adminUser.setEmail("admin@example.com");
                adminUser.setStatus(UserStatus.ACTIVE);
                adminUser.setRoles(Set.of(adminRole));
                userRepository.save(adminUser);
                System.out.println("Default admin user created: admin / admin123");
            }
        };
    }
}
