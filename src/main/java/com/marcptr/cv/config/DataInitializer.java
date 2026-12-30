package com.marcptr.cv.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.marcptr.cv.model.User;
import com.marcptr.cv.model.enums.Role;
import com.marcptr.cv.repository.UserRepository;

@Configuration
public class DataInitializer {
    @Value("${admin.username}")
    private String username;
    @Value("${admin.email}")
    private String email;
    @Value("${admin.password}")
    private String password;


    @Bean
    CommandLineRunner initAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {

            boolean adminExists = userRepository.existsByRole(Role.ROLE_ADMIN);

            if (!adminExists) {
                User admin = User.builder()
                        .username(username)
                        .email(
                                email)
                        .password(
                                passwordEncoder.encode(password))
                        .role(
                                Role.ROLE_ADMIN)
                        .build();
                userRepository.save(admin);
            }
        };
    }
}