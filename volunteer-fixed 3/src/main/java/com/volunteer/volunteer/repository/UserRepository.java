package com.volunteer.volunteer.repository;

import com.volunteer.volunteer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(String role);

    List<User> findByRoleAndStatus(String role, String status);
}
