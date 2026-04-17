package com.example.employeeattendance.domain.valueobject;

import java.time.LocalTime;

/**
 * 时间点值对象（不做时区相关处理）。
 */
public record TimeOfDay(LocalTime value) {
    public TimeOfDay {
        if (value == null) {
            throw new IllegalArgumentException("TimeOfDay cannot be null");
        }
    }

    public static TimeOfDay of(LocalTime value) {
        return new TimeOfDay(value);
    }
}

