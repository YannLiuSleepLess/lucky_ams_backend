package com.example.employeeattendance.infra.persistence.dto;

import lombok.Data;

@Data
public class MonthlyAttendanceStatsAgg {
    private long workDays;
    private long lateDays;
    private long earlyLeaveDays;
    private int totalLateMinutes;
    private int totalEarlyLeaveMinutes;
}

