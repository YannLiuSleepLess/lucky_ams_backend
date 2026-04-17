package com.example.employeeattendance.domain.valueobject;

import java.time.Duration;
import java.time.LocalTime;

/**
 * 标准上下班时间及宽容。
 */
public record WorkSchedule(
        LocalTime standardStart,
        LocalTime standardEnd,
        Duration tolerance
) {
    public WorkSchedule {
        if (standardStart == null || standardEnd == null || tolerance == null) {
            throw new IllegalArgumentException("WorkSchedule params cannot be null");
        }
        if (!standardEnd.isAfter(standardStart)) {
            throw new IllegalArgumentException("standardEnd must be after standardStart");
        }
        if (tolerance.isNegative()) {
            throw new IllegalArgumentException("tolerance cannot be negative");
        }
    }

    public static WorkSchedule of(LocalTime standardStart, LocalTime standardEnd, Duration tolerance) {
        return new WorkSchedule(standardStart, standardEnd, tolerance);
    }
}

