package com.example.employeeattendance.api.controller;

import com.example.employeeattendance.api.dto.user.CreateUserRequestDTO;
import com.example.employeeattendance.api.vo.UserVO;
import com.example.employeeattendance.app.usecase.department.DepartmentApplicationService;
import com.example.employeeattendance.app.usecase.user.UserApplicationService;
import com.example.employeeattendance.common.api.ApiResponse;
import com.example.employeeattendance.domain.aggregate.Department;
import com.example.employeeattendance.domain.aggregate.User;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserApplicationService userApplicationService;
    private final DepartmentApplicationService departmentApplicationService;

    public UserController(UserApplicationService userApplicationService,
                          DepartmentApplicationService departmentApplicationService) {
        this.userApplicationService = userApplicationService;
        this.departmentApplicationService = departmentApplicationService;
    }

    @GetMapping("/page")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<List<UserVO>> pageUsers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String role
    ) {
        List<User> users = userApplicationService.pageUsersByConditions(username, departmentId, role, page, size);
        
        // 批量查询部门信息，避免循环查询
        Map<Long, String> departmentMap = departmentApplicationService.getDepartmentNameMap();
        
        List<UserVO> userVOs = users.stream()
                .map(user -> {
                    String departmentName = "";
                    if (user.getDepartmentId() != null) {
                        departmentName = departmentMap.getOrDefault(user.getDepartmentId().value(), "");
                    }
                    return new UserVO(
                            user.getId().value(),
                            user.getUsername(),
                            user.getRole() != null ? user.getRole().name() : null,
                            departmentName
                    );
                })
                .collect(Collectors.toList());
        return ApiResponse.success(userVOs);
    }

    @GetMapping("/count")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<Long> countUsers(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String role
    ) {
        long count;
        if (username != null || departmentId != null || role != null) {
            count = userApplicationService.countUsersByConditions(username, departmentId, role);
        } else {
            count = userApplicationService.countUsers();
        }
        return ApiResponse.success(count);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<Long> createUser(@RequestBody @Valid CreateUserRequestDTO request) {
        Long id = userApplicationService.createUser(
                request.username(),
                request.password(),
                request.departmentId(),
                request.role()
        );
        return ApiResponse.success(id);
    }
}
