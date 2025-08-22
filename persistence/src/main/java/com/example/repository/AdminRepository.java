package com.example.repository;

import com.example.entities.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AdminRepository extends JpaRepository<Admin, String>{
    boolean existsByName(String name);
    boolean existsByEmail(String email);


    Optional<Admin> findByName(String name);
    Optional<Admin> findByEmail(String email);
}
