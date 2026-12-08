package com.mulashift.user.service;

import java.nio.charset.StandardCharsets;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

@Service
public class UserServiceImpl implements UserService {

    /** BCrypt only uses the first 72 bytes of a password, so longer passwords are refused. */
    private static final int BCRYPT_MAX_BYTES = 72;

    /** ADMIN accounts cannot be created through public registration. */
    private static final Set<Role> SELF_REGISTRABLE_ROLES = EnumSet.of(Role.CUSTOMER, Role.VENDOR);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (!SELF_REGISTRABLE_ROLES.contains(request.role())) {
            throw new RoleNotAllowedException(request.role());
        }
        if (request.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new InvalidPasswordException("Password must not be longer than " + BCRYPT_MAX_BYTES + " bytes.");
        }

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        // Friendly early check, done before the slow hashing. The unique index in the database is the real
        // guarantee, because two requests can pass this check at the same moment.
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyRegisteredException();
        }

        String passwordHash = passwordEncoder.encode(request.password());
        User user = userMapper.toEntity(request.name().trim(), email, request.phone().trim(), passwordHash, request.role());
        try {
            return userMapper.toResponse(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException ex) {
            throw new EmailAlreadyRegisteredException();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return userRepository.findById(id)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}
