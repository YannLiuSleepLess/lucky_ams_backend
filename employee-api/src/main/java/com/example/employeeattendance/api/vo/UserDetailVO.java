package com.example.employeeattendance.api.vo;

import com.example.employeeattendance.common.constants.Roles;

import java.util.Set;

public record UserDetailVO(
        String username,
        Set<Roles> roles,
        String departmentName
) {
}