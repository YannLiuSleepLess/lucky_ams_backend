package com.example.employeeattendance.domain.valueobject;

import java.util.Objects;

/**
 * 用户标识值对象。
 */
public record UserId(Long value) {
    public UserId {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException("UserId must be positive");
        }
    }

    public static UserId of(Long value) {
        return new UserId(value);
    }

    @Override
    public String toString() {
        return Objects.toString(value);
    }
}

