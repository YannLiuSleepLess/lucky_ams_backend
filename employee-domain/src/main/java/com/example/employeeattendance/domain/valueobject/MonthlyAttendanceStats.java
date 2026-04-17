package com.example.employeeattendance.domain.valueobject;

/**
 * 月度考勤统计结果（值对象）。
 */
public record MonthlyAttendanceStats(
        String monthKey,
        long workDays,
        long lateDays,
        long earlyLeaveDays,
        int totalLateMinutes,
        int totalEarlyLeaveMinutes
) {
}

