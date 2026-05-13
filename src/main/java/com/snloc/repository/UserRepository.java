package com.snloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.snloc.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
  
    long countByEnabled(boolean enabled);
}
