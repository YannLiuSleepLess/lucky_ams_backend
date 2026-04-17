package com.example.employeeattendance.api.vo;

public record AttendanceMonthlyStatsVO(
        String monthKey,
        long workDays,
        long lateDays,
        long earlyLeaveDays,
        int totalLateMinutes,
        int totalEarlyLeaveMinutes
) {
}

