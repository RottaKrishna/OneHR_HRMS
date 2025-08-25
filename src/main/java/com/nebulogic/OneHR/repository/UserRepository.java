package com.nebulogic.OneHR.repository;

import com.nebulogic.OneHR.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    
    // Find user by email
    Optional<User> findByEmail(String email);
    
    // Find user by employee ID
    Optional<User> findByEmployeeId(Integer employeeId);

    boolean existsByEmployeeId(Integer employeeId);
    
    // Check if email exists
    boolean existsByEmail(String email);
    
    // Find active users
    List<User> findByIsActiveTrue();
}