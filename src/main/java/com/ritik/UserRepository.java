package com.ritik;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * UserRepository - handles all database operations for the User entity.
 * Spring Data JPA auto-implements CRUD methods.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Find a user by their email address.
     * Used during login and to check if email already exists.
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if an email address is already registered.
     * Used during signup validation.
     */
    boolean existsByEmail(String email);
}