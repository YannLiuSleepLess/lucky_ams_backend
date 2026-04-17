package com.example.employeeattendance.domain.service;

import java.time.Duration;
import java.time.LocalTime;

/**
 * 加班计算规则领域服务。
 */
public class OvertimeDomainService {
    public long calcRequestedMinutes(LocalTime start, LocalTime end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("start/end cannot be null");
        }
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("overtime end time must be after start time");
        }
        long minutes = Duration.between(start, end).toMinutes();
        if (minutes <= 0) {
            throw new IllegalArgumentException("overtime minutes invalid");
        }
        return minutes;
    }
}

