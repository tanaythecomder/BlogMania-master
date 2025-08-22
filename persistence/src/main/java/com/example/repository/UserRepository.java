package com.example.repository;

import com.example.entities.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<Users, String> {
    boolean existsByEmail(String email);


    Optional<Users> findByEmail(String email);
}
