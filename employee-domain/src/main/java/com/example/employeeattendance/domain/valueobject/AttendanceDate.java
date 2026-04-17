package com.example.employeeattendance.domain.valueobject;

import java.time.LocalDate;

public record AttendanceDate(LocalDate value) {
    public AttendanceDate {
        if (value == null) {
            throw new IllegalArgumentException("AttendanceDate cannot be null");
        }
    }

    public static AttendanceDate of(LocalDate value) {
        return new AttendanceDate(value);
    }

    public String toMonthKey() {
        return value.getYear() + "-" + String.format("%02d", value.getMonthValue());
    }
}

