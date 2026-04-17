package com.example.employeeattendance.api.dto.overtime;

import jakarta.validation.constraints.Size;

public record OvertimeOpinionRequestDTO(
        @Size(max = 500)
        String opinion
) {
}

