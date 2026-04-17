package com.example.employeeattendance.api.dto.department;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RenameDepartmentRequestDTO(
        @NotBlank
        @Size(max = 64)
        String newName
) {
}

