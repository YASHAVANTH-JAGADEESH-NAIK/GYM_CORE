package com.gymmanager.app.config;

import com.gymmanager.app.admin.GymAdmin;
import com.gymmanager.app.admin.GymAdminRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Bean
    CommandLineRunner createInitialAdmin(
            GymAdminRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username}") String username,
            @Value("${app.admin.password}") String password) {
        return args -> {
            if (repository.count() == 0) {
                GymAdmin admin = new GymAdmin();
                admin.setUsername(username);
                admin.setPassword(passwordEncoder.encode(password));
                repository.save(admin);
                System.out.println("Initial gym admin created for username: " + username);
            }
        };
    }
}
