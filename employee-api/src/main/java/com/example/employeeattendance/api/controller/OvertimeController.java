package com.example.employeeattendance.api.controller;

import com.example.employeeattendance.api.dto.overtime.OvertimeApplyRequestDTO;
import com.example.employeeattendance.api.dto.overtime.OvertimeOpinionRequestDTO;
import com.example.employeeattendance.api.mapper.ApprovalRecordMapper;
import com.example.employeeattendance.api.mapper.OvertimeApplicationMapper;
import com.example.employeeattendance.api.vo.ApprovalRecordVO;
import com.example.employeeattendance.api.vo.OvertimeApplicationVO;
import com.example.employeeattendance.app.usecase.department.DepartmentApplicationService;
import com.example.employeeattendance.app.usecase.overtime.OvertimeApplicationService;
import com.example.employeeattendance.app.usecase.user.UserApplicationService;
import com.example.employeeattendance.common.api.ApiResponse;
import com.example.employeeattendance.domain.aggregate.ApprovalRecord;
import com.example.employeeattendance.domain.aggregate.OvertimeApplication;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/overtime")
public class OvertimeController {
    private final OvertimeApplicationService overtimeApplicationService;
    private final UserApplicationService userApplicationService;
    private final DepartmentApplicationService departmentApplicationService;
    private final OvertimeApplicationMapper overtimeApplicationMapper;
    private final ApprovalRecordMapper approvalRecordMapper;

    public OvertimeController(OvertimeApplicationService overtimeApplicationService,
                              UserApplicationService userApplicationService,
                              DepartmentApplicationService departmentApplicationService,
                              OvertimeApplicationMapper overtimeApplicationMapper,
                              ApprovalRecordMapper approvalRecordMapper) {
        this.overtimeApplicationService = overtimeApplicationService;
        this.userApplicationService = userApplicationService;
        this.departmentApplicationService = departmentApplicationService;
        this.overtimeApplicationMapper = overtimeApplicationMapper;
        this.approvalRecordMapper = approvalRecordMapper;
    }

    @PostMapping("/applications")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER','ROLE_EMPLOYEE')")
    public ApiResponse<Long> apply(@RequestBody @Valid OvertimeApplyRequestDTO request) {
        Long id = overtimeApplicationService.applyOvertime(
                request.workDate(),
                request.startTime(),
                request.endTime(),
                request.reason()
        );
        return ApiResponse.success(id);
    }

    @GetMapping("/my")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER','ROLE_EMPLOYEE')")
    public ApiResponse<List<OvertimeApplicationVO>> listMy(
            @RequestParam
            @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "monthKey must be yyyy-MM")
            String monthKey) {
        List<OvertimeApplication> list = overtimeApplicationService.listMyOvertimes(monthKey);
        return ApiResponse.success(list.stream().map(overtimeApplicationMapper::toVO).toList());
    }

    @GetMapping("/department")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER')")
    public ApiResponse<List<OvertimeApplicationVO>> listDepartment(
            @RequestParam
            @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "yearMonth must be yyyy-MM")
            String yearMonth,
            @RequestParam(required = false) String state,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<OvertimeApplication> list = overtimeApplicationService.pageDepartmentOvertimes(yearMonth, state, page, size);

        // 批量查询用户名
        List<Long> userIds = list.stream().map(app -> app.getUserId().value()).collect(Collectors.toList());
        Map<Long, String> usernameMap = userApplicationService.getUsernamesByIds(userIds);

        // 批量查询部门名称
        List<Long> deptIds = list.stream().map(app -> app.getDepartmentId().value()).collect(Collectors.toList());
        Map<Long, String> departmentNameMap = departmentApplicationService.getDepartmentNamesByIds(deptIds);

        // 构造VO列表
        List<OvertimeApplicationVO> voList = list.stream().map(app -> {
            Long userId = app.getUserId().value();
            Long deptId = app.getDepartmentId().value();
            String username = usernameMap.getOrDefault(userId, "");
            String deptName = departmentNameMap.getOrDefault(deptId, "");
            return new OvertimeApplicationVO(
                    app.getId(),
                    userId,
                    username,
                    deptId,
                    deptName,
                    app.getWorkDate().value(),
                    app.getStartTime().value(),
                    app.getEndTime().value(),
                    app.getRequestedMinutes(),
                    app.getApprovedMinutes(),
                    app.getState().name(),
                    app.getReason(),
                    app.getLastManagerOpinion()
            );
        }).collect(Collectors.toList());

        return ApiResponse.success(voList);
    }

    @GetMapping("/department/count")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER')")
    public ApiResponse<Long> countDepartment(
            @RequestParam
            @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "yearMonth must be yyyy-MM")
            String yearMonth,
            @RequestParam(required = false) String state) {
        long count = overtimeApplicationService.countDepartmentOvertimes(yearMonth, state);
        return ApiResponse.success(count);
    }

    @PostMapping("/{overtimeId}/approve")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER')")
    public ApiResponse<Void> approve(@PathVariable Long overtimeId,
                                     @RequestBody @Valid OvertimeOpinionRequestDTO request) {
        overtimeApplicationService.approve(overtimeId, request.opinion());
        return ApiResponse.success();
    }

    @PostMapping("/{overtimeId}/reject")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER')")
    public ApiResponse<Void> reject(@PathVariable Long overtimeId,
                                    @RequestBody @Valid OvertimeOpinionRequestDTO request) {
        overtimeApplicationService.reject(overtimeId, request.opinion());
        return ApiResponse.success();
    }

    @PostMapping("/{overtimeId}/revoke")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER','ROLE_EMPLOYEE')")
    public ApiResponse<Void> revoke(@PathVariable Long overtimeId,
                                    @RequestBody @Valid OvertimeOpinionRequestDTO request) {
        overtimeApplicationService.revoke(overtimeId, request.opinion());
        return ApiResponse.success();
    }

    @GetMapping("/{overtimeId}/approvals")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER','ROLE_EMPLOYEE')")
    public ApiResponse<List<ApprovalRecordVO>> approvals(@PathVariable Long overtimeId) {
        List<ApprovalRecord> list = overtimeApplicationService.listApprovalsByOvertime(overtimeId);
        return ApiResponse.success(list.stream().map(approvalRecordMapper::toVO).toList());
    }

    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<List<OvertimeApplicationVO>> listAll(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        // 解析日期
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;

        List<OvertimeApplication> list = overtimeApplicationService.pageOvertimes(username, departmentId, state, start, end, page, size);

        // 批量查询用户名
        List<Long> userIds = list.stream().map(app -> app.getUserId().value()).collect(Collectors.toList());
        Map<Long, String> usernameMap = userApplicationService.getUsernamesByIds(userIds);

        // 批量查询部门名称
        List<Long> deptIds = list.stream().map(app -> app.getDepartmentId().value()).collect(Collectors.toList());
        Map<Long, String> departmentNameMap = departmentApplicationService.getDepartmentNamesByIds(deptIds);

        // 构造VO列表
        List<OvertimeApplicationVO> voList = list.stream().map(app -> {
            Long userId = app.getUserId().value();
            Long deptId = app.getDepartmentId().value();
            String userName = usernameMap.getOrDefault(userId, "");
            String deptName = departmentNameMap.getOrDefault(deptId, "");
            return new OvertimeApplicationVO(
                    app.getId(),
                    userId,
                    userName,
                    deptId,
                    deptName,
                    app.getWorkDate().value(),
                    app.getStartTime().value(),
                    app.getEndTime().value(),
                    app.getRequestedMinutes(),
                    app.getApprovedMinutes(),
                    app.getState().name(),
                    app.getReason(),
                    app.getLastManagerOpinion()
            );
        }).collect(Collectors.toList());

        return ApiResponse.success(voList);
    }

    @GetMapping("/all/count")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<Long> countAll(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        // 解析日期
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;

        long count = overtimeApplicationService.countOvertimes(username, departmentId, state, start, end);
        return ApiResponse.success(count);
    }
}

