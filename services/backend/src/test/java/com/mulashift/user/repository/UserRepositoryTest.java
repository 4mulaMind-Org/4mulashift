package com.mulashift.user.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import com.mulashift.user.entity.Role;
import com.mulashift.user.entity.User;

/**
 * Integration test against the real PostgreSQL from docker-compose (containers must be running).
 * Each test is rolled back. Test emails are random, so they never collide with real accounts.
 * Starting the context also makes Hibernate validate the User entity against the users table.
 */
@SpringBootTest
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private static String randomSuffix() {
        return UUID.randomUUID().toString().substring(0, 8);
    }

    private static User userWithEmail(String email) {
        return new User("Test User", email, "9876543210", "not-a-real-hash", Role.CUSTOMER);
    }

    @Test
    void savesAndFindsAUserByEmail() {
        String email = "user-" + randomSuffix() + "@test.local";
        userRepository.saveAndFlush(userWithEmail(email));

        var found = userRepository.findByEmail(email);

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isNotNull();
        assertThat(found.get().getRole()).isEqualTo(Role.CUSTOMER);
        assertThat(found.get().getCreatedAt()).isNotNull();
    }

    @Test
    void existsByEmailIsTrueOnlyForASavedUser() {
        String email = "user-" + randomSuffix() + "@test.local";
        assertThat(userRepository.existsByEmail(email)).isFalse();

        userRepository.saveAndFlush(userWithEmail(email));

        assertThat(userRepository.existsByEmail(email)).isTrue();
    }

    @Test
    void theDatabaseRejectsEmailsThatDifferOnlyByCase() {
        String mixedCase = "Case-" + randomSuffix() + "@Test.local";
        userRepository.saveAndFlush(userWithEmail(mixedCase));

        assertThatThrownBy(() -> userRepository.saveAndFlush(userWithEmail(mixedCase.toLowerCase())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
