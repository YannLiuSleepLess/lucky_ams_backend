package com.example.employeeattendance.api.vo;

public record TokenVO(
        String accessToken,
        String tokenType
) {
    public TokenVO(String accessToken) {
        this(accessToken, "Bearer");
    }
}

