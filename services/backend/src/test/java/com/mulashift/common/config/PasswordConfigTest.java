package com.mulashift.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;


/** Shows what BCrypt guarantees: no plain text, verification works, and every hash has its own salt. */
class PasswordConfigTest {

    private final PasswordEncoder encoder = new PasswordConfig().passwordEncoder();

    @Test
    void theHashIsNotThePasswordAndCanBeVerified() {
        String hash = encoder.encode("S3cret-pass");

        assertThat(hash).isNotEqualTo("S3cret-pass").startsWith("$2");
        assertThat(encoder.matches("S3cret-pass", hash)).isTrue();
        assertThat(encoder.matches("wrong-pass", hash)).isFalse();
    }

    @Test
    void theSamePasswordGivesDifferentHashesBecauseOfTheSalt() {
        assertThat(encoder.encode("S3cret-pass")).isNotEqualTo(encoder.encode("S3cret-pass"));
    }
}
