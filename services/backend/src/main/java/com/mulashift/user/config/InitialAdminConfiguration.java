package com.mulashift.user.config;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mulashift.user.entity.Role;
import com.mulashift.user.entity.User;
import com.mulashift.user.repository.UserRepository;

@Configuration
public class InitialAdminConfiguration {

    @Bean
    ApplicationRunner bootstrapAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.security.bootstrap-admin.email:}") String configuredEmail,
            @Value("${app.security.bootstrap-admin.password:}") String configuredPassword) {
        return arguments -> {
            if (configuredEmail.isBlank() && configuredPassword.isBlank()) {
                return;
            }
            if (configuredEmail.isBlank() || configuredPassword.isBlank()) {
                throw new IllegalStateException(
                        "Set both ADMIN_BOOTSTRAP_EMAIL and ADMIN_BOOTSTRAP_PASSWORD, or leave both empty.");
            }
            if (configuredPassword.length() < 12
                    || configuredPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new IllegalStateException(
                        "ADMIN_BOOTSTRAP_PASSWORD must be at least 12 characters and at most 72 UTF-8 bytes.");
            }

            String email = configuredEmail.trim().toLowerCase(Locale.ROOT);
            var existing = userRepository.findByEmail(email);
            if (existing.isPresent()) {
                if (existing.get().getRole() != Role.ADMIN) {
                    throw new IllegalStateException("The configured bootstrap email already belongs to a non-admin user.");
                }
                return;
            }

            userRepository.saveAndFlush(new User(
                    "Local Admin", email, "0000000000", passwordEncoder.encode(configuredPassword), Role.ADMIN));
        };
    }
}
