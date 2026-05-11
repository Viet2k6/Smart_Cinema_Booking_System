package com.example.smart_cinema_booking_system.repository;

import com.example.smart_cinema_booking_system.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {
    User findByUsername(String username);

    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}