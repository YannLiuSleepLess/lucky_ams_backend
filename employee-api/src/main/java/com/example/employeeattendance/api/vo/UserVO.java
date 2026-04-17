package com.example.employeeattendance.api.vo;

public record UserVO(
        Long id,
        String username,
        String role,
        String departmentName
) {
}

