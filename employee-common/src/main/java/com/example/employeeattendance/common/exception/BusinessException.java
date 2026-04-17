package com.example.employeeattendance.common.exception;

import com.example.employeeattendance.common.api.ResultCode;

/**
 * 领域/应用层抛出的业务异常，最终由全局异常处理器统一返回。
 */
public class BusinessException extends RuntimeException {
    private final ResultCode resultCode;

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.resultCode = resultCode;
    }

    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.resultCode = resultCode;
    }

    public ResultCode getResultCode() {
        return resultCode;
    }
}

