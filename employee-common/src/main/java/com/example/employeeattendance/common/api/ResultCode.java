package com.example.employeeattendance.common.api;

/**
 * 统一业务返回码。
 */
public enum ResultCode {
    SUCCESS(0, "success"),
    UNAUTHORIZED(401, "unauthorized"),
    FORBIDDEN(403, "forbidden"),
    BAD_REQUEST(400, "bad request"),
    INTERNAL_ERROR(500, "internal error"),

    // Domain/business error examples
    USERNAME_OR_PASSWORD_WRONG(10001, "用户名或密码错误"),
    USER_NOT_FOUND(10002, "用户不存在"),
    DEPARTMENT_NOT_FOUND(10003, "部门不存在"),
    DUPLICATE_CHECKIN(10004, "重复打卡"),
    DUPLICATE_CHECKOUT(10010, "重复打卡"),
    ATTENDANCE_RECORD_NOT_FOUND(10005, "考勤记录不存在"),
    OVERTIME_ALREADY_PROCESSED(10006, "加班申请已处理"),
    OVERTIME_NOT_FOUND(10007, "加班申请不存在"),
    APPROVAL_NOT_ALLOWED(10008, "当前用户无权审批"),
    APPROVAL_RECORD_NOT_FOUND(10009, "审批记录不存在");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}

