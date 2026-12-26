package com.javasecuritylab.security.jwt;

import com.javasecuritylab.model.JwtValidation;
import com.javasecuritylab.model.Role;
import java.time.Duration;

public interface JwtProvider {
    String create(String username, Role role, Duration lifetime);
    JwtValidation validate(String token);
}
