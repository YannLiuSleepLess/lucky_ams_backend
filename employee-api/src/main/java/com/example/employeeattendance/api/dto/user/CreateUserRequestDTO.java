package com.example.employeeattendance.api.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequestDTO(
        @NotBlank
        @Size(min = 3, max = 32)
        String username,

        @NotBlank
        @Size(min = 6, max = 20)
        String password,

        Long departmentId,

        @NotBlank
        String role
) {
}
