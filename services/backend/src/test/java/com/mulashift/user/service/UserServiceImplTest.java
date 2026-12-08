package com.mulashift.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.mulashift.user.dto.RegisterRequest;
import com.mulashift.user.dto.UserResponse;
import com.mulashift.user.entity.Role;
import com.mulashift.user.entity.User;
import com.mulashift.user.exception.EmailAlreadyRegisteredException;
import com.mulashift.user.exception.InvalidPasswordException;
import com.mulashift.user.exception.RoleNotAllowedException;
import com.mulashift.user.exception.UserNotFoundException;
import com.mulashift.user.mapper.UserMapper;
import com.mulashift.user.repository.UserRepository;

/** Unit test: no Spring and no database. */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, passwordEncoder, new UserMapper());
    }

    private static RegisterRequest request(String email, String password, Role role) {
        return new RegisterRequest("Asha Verma", email, "9876543210", password, role);
    }

    @Test
    void storesTheHashAndNeverThePassword() {
        when(userRepository.existsByEmail("asha@example.com")).thenReturn(false);
        when(passwordEncoder.encode("S3cret-pass")).thenReturn("HASHED");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.register(request("asha@example.com", "S3cret-pass", Role.CUSTOMER));

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("HASHED");
        assertThat(saved.getValue().getPasswordHash()).isNotEqualTo("S3cret-pass");
        assertThat(response.role()).isEqualTo(Role.CUSTOMER);
    }

    @Test
    void normalisesTheEmailToLowerCaseWithoutSpaces() {
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("S3cret-pass")).thenReturn("HASHED");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.register(request("  Test@Example.COM ", "S3cret-pass", Role.VENDOR));

        assertThat(response.email()).isEqualTo("test@example.com");
    }

    @Test
    void rejectsADuplicateEmailBeforeHashing() {
        when(userRepository.existsByEmail("asha@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(request("asha@example.com", "S3cret-pass", Role.CUSTOMER)))
                .isInstanceOf(EmailAlreadyRegisteredException.class);
        verify(passwordEncoder, never()).encode(any());
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void translatesADatabaseUniqueViolationIntoEmailAlreadyRegistered() {
        when(userRepository.existsByEmail("asha@example.com")).thenReturn(false);
        when(passwordEncoder.encode("S3cret-pass")).thenReturn("HASHED");
        when(userRepository.saveAndFlush(any(User.class))).thenThrow(new DataIntegrityViolationException("duplicate key"));

        assertThatThrownBy(() -> userService.register(request("asha@example.com", "S3cret-pass", Role.CUSTOMER)))
                .isInstanceOf(EmailAlreadyRegisteredException.class);
    }

    @Test
    void refusesToCreateAnAdminThroughPublicRegistration() {
        assertThatThrownBy(() -> userService.register(request("admin@example.com", "S3cret-pass", Role.ADMIN)))
                .isInstanceOf(RoleNotAllowedException.class);
        verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void refusesAPasswordLongerThan72Bytes() {
        String tooLong = "a".repeat(73);

        assertThatThrownBy(() -> userService.register(request("asha@example.com", tooLong, Role.CUSTOMER)))
                .isInstanceOf(InvalidPasswordException.class);
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void getByIdReturnsTheUser() {
        User user = new User("Asha Verma", "asha@example.com", "9876543210", "HASHED", Role.CUSTOMER);
        ReflectionTestUtils.setField(user, "id", 5L);
        when(userRepository.findById(5L)).thenReturn(Optional.of(user));

        UserResponse response = userService.getById(5L);

        assertThat(response.id()).isEqualTo(5L);
        assertThat(response.email()).isEqualTo("asha@example.com");
    }

    @Test
    void getByIdThrowsWhenTheUserIsMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(99L)).isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void theResponseTypeCannotCarryPasswordData() {
        assertThat(Arrays.stream(UserResponse.class.getRecordComponents()).map(RecordComponent::getName))
                .doesNotContain("password", "passwordHash");
    }
}
