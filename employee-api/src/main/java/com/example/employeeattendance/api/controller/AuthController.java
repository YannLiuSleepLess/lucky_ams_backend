package com.example.employeeattendance.api.controller;

import com.example.employeeattendance.api.dto.LoginRequestDTO;
import com.example.employeeattendance.api.vo.TokenVO;
import com.example.employeeattendance.api.vo.UserDetailVO;
import com.example.employeeattendance.app.usecase.auth.AuthApplicationService;
import com.example.employeeattendance.app.usecase.department.DepartmentApplicationService;
import com.example.employeeattendance.common.api.ApiResponse;
import com.example.employeeattendance.common.security.AccessTokenService;
import com.example.employeeattendance.common.security.CurrentUser;
import com.example.employeeattendance.common.security.CurrentUserProvider;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthApplicationService authApplicationService;
    private final AccessTokenService accessTokenService;
    private final CurrentUserProvider currentUserProvider;
    private final DepartmentApplicationService departmentApplicationService;

    public AuthController(AuthApplicationService authApplicationService,
                          AccessTokenService accessTokenService,
                          CurrentUserProvider currentUserProvider,
                          DepartmentApplicationService departmentApplicationService) {
        this.authApplicationService = authApplicationService;
        this.accessTokenService = accessTokenService;
        this.currentUserProvider = currentUserProvider;
        this.departmentApplicationService = departmentApplicationService;
    }

    @PostMapping("/login")
    public ApiResponse<TokenVO> login(@RequestBody @Valid LoginRequestDTO request) {
        CurrentUser currentUser = authApplicationService.login(request.username(), request.password());
        String token = accessTokenService.createToken(currentUser);
        return ApiResponse.success(new TokenVO(token));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization != null && !authorization.isBlank()) {
            // 兼容 "Bearer <token>"
            String token = authorization.trim();
            if (token.toLowerCase().startsWith("bearer ")) {
                token = token.substring(7).trim();
            }
            accessTokenService.logout(token, Duration.ofSeconds(0));
        }
        return ApiResponse.success();
    }

    @GetMapping("/user-info")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER','ROLE_EMPLOYEE')")
    public ApiResponse<UserDetailVO> getUserInfo() {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        String departmentName = "";
        if (currentUser.departmentId() != null) {
            var departments = departmentApplicationService.listDepartments();
            for (var dept : departments) {
                if (dept.getId().value().equals(currentUser.departmentId())) {
                    departmentName = dept.getName();
                    break;
                }
            }
        }
        return ApiResponse.success(new UserDetailVO(
                currentUser.username(),
                currentUser.roles(),
                departmentName
        ));
    }
}

