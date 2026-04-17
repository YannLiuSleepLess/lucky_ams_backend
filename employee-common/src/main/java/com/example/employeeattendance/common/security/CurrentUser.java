package com.example.employeeattendance.common.security;

import com.example.employeeattendance.common.constants.Roles;

import java.util.Set;

/**
 * 当前登录用户上下文（从 JWT/安全上下文解析而来）。
 */
public record CurrentUser(
        Long userId,
        String username,
        Long departmentId,
        Set<Roles> roles
) {
}

