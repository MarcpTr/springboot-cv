package com.marcptr.cv.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.marcptr.cv.model.User;
import com.marcptr.cv.model.enums.Role;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByRole(Role roleAdmin);
}