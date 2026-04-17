package com.example.employeeattendance.api.dto.department;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDepartmentRequestDTO(
        @NotBlank
        @Size(max = 64)
        String name,

        @Size(max = 256)
        String description
) {
}

