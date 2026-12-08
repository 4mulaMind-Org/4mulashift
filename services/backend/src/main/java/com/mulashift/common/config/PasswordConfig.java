package com.mulashift.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Password hashing. Only the spring-security-crypto library is used, so this does not turn on
 * Spring Security's protection of every endpoint (that comes with the authentication step).
 */
@Configuration
public class PasswordConfig {

    /** BCrypt adds a random salt to every hash and is deliberately slow, which makes guessing expensive. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
