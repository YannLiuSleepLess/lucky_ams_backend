package com.example.employeeattendance.api.dto.overtime;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record OvertimeApplyRequestDTO(
        @NotNull
        LocalDate workDate,
        @NotNull
        @JsonFormat(pattern = "HH:mm")
        LocalTime startTime,
        @NotNull
        @JsonFormat(pattern = "HH:mm")
        LocalTime endTime,
        @Size(max = 500)
        @NotBlank
        String reason
) {
}

