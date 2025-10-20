package com.auction.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.auction.models.user.User;

import java.util.Optional;


public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
