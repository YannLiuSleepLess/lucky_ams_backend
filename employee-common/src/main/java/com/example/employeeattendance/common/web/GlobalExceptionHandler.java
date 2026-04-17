package com.example.employeeattendance.common.web;

import com.example.employeeattendance.common.api.ApiResponse;
import com.example.employeeattendance.common.api.ResultCode;
import com.example.employeeattendance.common.exception.BusinessException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Objects;

/**
 * 全局统一异常捕获：避免 Controller 返回多套格式。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> handleBusiness(BusinessException ex) {
        // 记录业务异常日志
        log.warn("Business exception: {}", ex.getMessage(), ex);
        ApiResponse<Object> body = ApiResponse.fail(ex.getResultCode(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.OK).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidation(MethodArgumentNotValidException ex) {
        String msg = "validation failed";
        if (!ex.getBindingResult().getFieldErrors().isEmpty()) {
            FieldError first = ex.getBindingResult().getFieldErrors().get(0);
            if (first != null && Objects.nonNull(first.getDefaultMessage())) {
                msg = first.getDefaultMessage();
            }
        }
        // 记录验证异常日志
        log.warn("Validation exception: {}", msg, ex);
        // 将验证错误信息返回给前端
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.fail(ResultCode.BAD_REQUEST, msg));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleConstraint(ConstraintViolationException ex) {
        // 记录约束违反异常日志
        log.warn("Constraint violation exception: {}", ex.getMessage(), ex);
        // 将错误信息返回给前端
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.fail(ResultCode.BAD_REQUEST, ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleUnknown(Exception ex) {
        // 记录详细的未知异常日志
        log.error("Unknown exception:", ex);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.fail(ResultCode.INTERNAL_ERROR));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalArg(IllegalArgumentException ex) {
        // 记录非法参数异常日志
        log.warn("Illegal argument exception: {}", ex.getMessage(), ex);
        // 将错误信息返回给前端
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.fail(ResultCode.BAD_REQUEST, ex.getMessage()));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Object>> handleIllegalState(IllegalStateException ex) {
        // 记录非法状态异常日志
        log.error("Illegal state exception: {}", ex.getMessage(), ex);
        // 将错误信息返回给前端
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.fail(ResultCode.INTERNAL_ERROR, ex.getMessage()));
    }
}
