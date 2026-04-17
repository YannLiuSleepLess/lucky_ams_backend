package com.example.employeeattendance.domain.valueobject;

public record DepartmentId(Long value) {
    public DepartmentId {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("DepartmentId must be positive");
        }
    }

    public static DepartmentId of(Long value) {
        return new DepartmentId(value);
    }
}

