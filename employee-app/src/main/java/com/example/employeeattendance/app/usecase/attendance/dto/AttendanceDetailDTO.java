package com.example.employeeattendance.app.usecase.attendance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceDetailDTO {
    private Long id;
    private Long userId;
    private LocalDate date;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private Integer lateMinutes;
    private Integer earlyLeaveMinutes;
}
