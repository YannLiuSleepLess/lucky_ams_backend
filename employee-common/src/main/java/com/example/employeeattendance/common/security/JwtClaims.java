package com.example.employeeattendance.common.security;

import com.example.employeeattendance.common.constants.Roles;

import java.time.Instant;
import java.util.Set;

public record JwtClaims(
        String jti,
        Long userId,
        String username,
        Long departmentId,
        Set<Roles> roles,
        Instant expiration
) {
}

