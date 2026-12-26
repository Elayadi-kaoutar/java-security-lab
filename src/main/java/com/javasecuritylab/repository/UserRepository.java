package com.javasecuritylab.repository;

import com.javasecuritylab.model.Role;
import com.javasecuritylab.model.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByUsername(String username);
    List<User> findAll();
    void save(String username, String passwordHash, Role role);
    void updateRole(String username, Role role);
}
