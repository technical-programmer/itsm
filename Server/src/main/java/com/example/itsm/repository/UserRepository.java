package com.example.itsm.repository;

import com.example.itsm.model.User;
import com.example.itsm.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
   Optional<User> findByEmail(String email);
   boolean existsByEmail(String email);
   List<User> findByRole(UserRole role);
   List<User> findByManagerId(Long manager_id);
   List<User> findByIsActive(boolean isActive);
}
