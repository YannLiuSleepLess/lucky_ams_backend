package com.example.employeeattendance.common.exception;

import com.example.employeeattendance.common.api.ResultCode;

/**
 * 简单封装，便于区分鉴权异常。
 */
public class UnauthorizedException extends BusinessException {
    public UnauthorizedException() {
        super(ResultCode.UNAUTHORIZED);
    }

    public UnauthorizedException(String message) {
        super(ResultCode.UNAUTHORIZED, message);
    }
}

