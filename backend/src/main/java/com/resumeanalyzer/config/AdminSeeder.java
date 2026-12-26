package com.resumeanalyzer.config;

import com.resumeanalyzer.entity.User;
import com.resumeanalyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates (or promotes) the admin account named by the ADMIN_EMAIL / ADMIN_PASSWORD environment
 * variables. Nothing is created when they are unset, so there is never a default admin password.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (adminEmail == null || adminEmail.isBlank()) {
            return;
        }
        String email = adminEmail.trim().toLowerCase();
        var existing = userRepository.findByEmail(email);
        if (existing.isPresent()) {
            User user = existing.get();
            if (!"ADMIN".equals(user.getRole())) {
                user.setRole("ADMIN");
                userRepository.save(user);
                log.info("Promoted existing user {} to ADMIN", email);
            }
            return;
        }
        if (adminPassword == null || adminPassword.length() < 8) {
            log.warn("ADMIN_EMAIL is set but ADMIN_PASSWORD is missing or shorter than 8 characters; admin not created");
            return;
        }
        userRepository.save(User.builder()
                .email(email)
                .fullName("Administrator")
                .password(passwordEncoder.encode(adminPassword))
                .role("ADMIN")
                .build());
        log.info("Created admin account {}", email);
    }
}
