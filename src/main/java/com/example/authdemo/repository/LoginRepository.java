package com.example.authdemo.repository;

import com.example.authdemo.model.Login;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LoginRepository extends JpaRepository<Login, Long> {
    Optional<Login> findByEmail(String email);  // ✅ change return type
    boolean existsByEmail(String email);
}
