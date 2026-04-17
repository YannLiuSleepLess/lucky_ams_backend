package com.example.employeeattendance.api.vo;

public record DepartmentVO(
        Long id,
        String name,
        String description,
        String managerName
) {
}

