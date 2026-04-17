package com.example.employeeattendance.app.usecase.attendance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyAttendanceStatsDTO {
    private String monthKey;
    private long workDays;
    private long lateDays;
    private long earlyLeaveDays;
    private int totalLateMinutes;
    private int totalEarlyLeaveMinutes;
}
