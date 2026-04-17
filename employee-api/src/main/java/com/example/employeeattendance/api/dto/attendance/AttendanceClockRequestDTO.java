package com.example.employeeattendance.api.dto.attendance;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record AttendanceClockRequestDTO(
        @NotNull
        LocalDate workDate,
        @NotNull
        @JsonFormat(pattern = "HH:mm")
        LocalTime time
) {
}

