package com.mulashift.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mulashift.user.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    /** The email is always passed in lower case, because it is stored in lower case. */
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
