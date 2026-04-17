package com.example.employeeattendance.api.controller;

import com.example.employeeattendance.api.dto.department.CreateDepartmentRequestDTO;
import com.example.employeeattendance.api.dto.department.RenameDepartmentRequestDTO;
import com.example.employeeattendance.api.mapper.UserMapper;
import com.example.employeeattendance.api.vo.DepartmentVO;
import com.example.employeeattendance.api.vo.UserVO;
import com.example.employeeattendance.app.usecase.department.DepartmentApplicationService;
import com.example.employeeattendance.common.api.ApiResponse;
import com.example.employeeattendance.domain.aggregate.Department;
import com.example.employeeattendance.domain.aggregate.User;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    private final DepartmentApplicationService departmentApplicationService;
    private final UserMapper userMapper;

    public DepartmentController(DepartmentApplicationService departmentApplicationService,
                                UserMapper userMapper) {
        this.departmentApplicationService = departmentApplicationService;
        this.userMapper = userMapper;
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<DepartmentVO> create(@RequestBody @Valid CreateDepartmentRequestDTO request) {
        Long id = departmentApplicationService.createDepartment(request.name(), request.description());
        DepartmentVO vo = new DepartmentVO(id, request.name().trim(), request.description(), null);
        return ApiResponse.success(vo);
    }

    @PutMapping("/{departmentId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<DepartmentVO> rename(@PathVariable Long departmentId,
                                            @RequestBody @Valid RenameDepartmentRequestDTO request) {
        Department dept = departmentApplicationService.renameDepartment(departmentId, request.newName());
        String managerName = null;
        if (dept.getManagerId() != null) {
            managerName = departmentApplicationService.getUsernameById(dept.getManagerId().value());
        }
        DepartmentVO vo = new DepartmentVO(
                dept.getId().value(),
                dept.getName(),
                dept.getDescription(),
                managerName
        );
        return ApiResponse.success(vo);
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<DepartmentVO>> list() {
        return ApiResponse.success(departmentApplicationService.listDepartments().stream()
                .map(dept -> {
                    String managerName = null;
                    if (dept.getManagerId() != null) {
                        managerName = departmentApplicationService.getUsernameById(dept.getManagerId().value());
                    }
                    return new DepartmentVO(
                            dept.getId().value(),
                            dept.getName(),
                            dept.getDescription(),
                            managerName
                    );
                })
                .toList());
    }

    @PostMapping("/{departmentId}/employees/{employeeId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<Void> assignEmployee(@PathVariable Long departmentId,
                                            @PathVariable Long employeeId) {
        departmentApplicationService.assignEmployeeToDepartment(employeeId, departmentId);
        return ApiResponse.success();
    }

    @GetMapping("/{departmentId}/employees")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER')")
    public ApiResponse<List<UserVO>> listEmployees(@PathVariable Long departmentId) {
        List<User> users = departmentApplicationService.listUsersByDepartment(departmentId);
        return ApiResponse.success(users.stream().map(userMapper::toVO).toList());
    }
}

