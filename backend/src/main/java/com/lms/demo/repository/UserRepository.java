package com.lms.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.lms.demo.model.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // find user by email (for login)
    Optional<User> findByEmail(String email);

    // check if email already exists (for registration)
    boolean existsByEmail(String email);
}
