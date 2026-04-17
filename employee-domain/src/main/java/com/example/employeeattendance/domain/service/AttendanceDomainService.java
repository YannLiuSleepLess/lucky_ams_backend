package com.example.employeeattendance.domain.service;

import com.example.employeeattendance.domain.valueobject.WorkSchedule;

import java.time.Duration;
import java.time.LocalTime;

/**
 * 考勤规则领域服务：负责迟到/早退计算。
 */
public class AttendanceDomainService {
    public int calcLateMinutes(LocalTime actualCheckInTime, WorkSchedule schedule) {
        LocalTime standardStart = schedule.standardStart();
        Duration tolerance = schedule.tolerance();
        LocalTime latestOnTime = standardStart.plus(tolerance);

        if (actualCheckInTime.isAfter(latestOnTime)) {
            return (int) Duration.between(latestOnTime, actualCheckInTime).toMinutes();
        }
        return 0;
    }

    public int calcEarlyLeaveMinutes(LocalTime actualCheckOutTime, WorkSchedule schedule) {
        LocalTime standardEnd = schedule.standardEnd();
        Duration tolerance = schedule.tolerance();
        // 允许的最早离岗时间
        LocalTime earliestAllowedEnd = standardEnd.minus(tolerance);

        if (actualCheckOutTime.isBefore(earliestAllowedEnd)) {
            return (int) Duration.between(actualCheckOutTime, earliestAllowedEnd).toMinutes();
        }
        return 0;
    }
}

