package com.example.employeeattendance.api.controller;

import com.example.employeeattendance.api.converter.AttendanceConverter;
import com.example.employeeattendance.api.dto.attendance.AttendanceClockRequestDTO;
import com.example.employeeattendance.api.vo.AttendanceDetailVO;
import com.example.employeeattendance.api.vo.AttendanceMonthlyStatsVO;
import com.example.employeeattendance.app.usecase.attendance.AttendanceApplicationService;
import com.example.employeeattendance.app.usecase.attendance.dto.AttendanceDetailDTO;
import com.example.employeeattendance.app.usecase.attendance.dto.MonthlyAttendanceStatsDTO;
import com.example.employeeattendance.app.usecase.department.DepartmentApplicationService;
import com.example.employeeattendance.app.usecase.user.UserApplicationService;
import com.example.employeeattendance.common.api.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {
    private final AttendanceApplicationService attendanceApplicationService;
    private final UserApplicationService userApplicationService;
    private final DepartmentApplicationService departmentApplicationService;
    private final AttendanceConverter attendanceConverter;

    @PostMapping("/checkin")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER','ROLE_EMPLOYEE')")
    public ApiResponse<Void> checkIn(@RequestBody @Valid AttendanceClockRequestDTO request) {
        attendanceApplicationService.clockIn(request.workDate(), request.time());
        return ApiResponse.success();
    }

    @PostMapping("/checkout")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER','ROLE_EMPLOYEE')")
    public ApiResponse<Void> checkOut(@RequestBody @Valid AttendanceClockRequestDTO request) {
        attendanceApplicationService.clockOut(request.workDate(), request.time());
        return ApiResponse.success();
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER','ROLE_EMPLOYEE')")
    public ApiResponse<AttendanceMonthlyStatsVO> stats(
            @RequestParam
            @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "monthKey must be yyyy-MM")
            String monthKey,
            @RequestParam(required = false) Long userId
    ) {
        MonthlyAttendanceStatsDTO stats = userId == null
                ? attendanceApplicationService.monthlyStatsForSelf(monthKey)
                : attendanceApplicationService.monthlyStatsForUser(userId, monthKey);

        return ApiResponse.success(attendanceConverter.toVO(stats));
    }

    @GetMapping("/monthly-details")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER','ROLE_EMPLOYEE')")
    public ApiResponse<List<AttendanceDetailVO>> getMonthlyDetails(
            @RequestParam @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "startDate must be yyyy-MM-dd") String startDate,
            @RequestParam @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "endDate must be yyyy-MM-dd") String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        List<AttendanceDetailDTO> records = attendanceApplicationService.getMonthlyDetailsForSelf(startDate, endDate, page, size);
        return ApiResponse.success(attendanceConverter.toVOList(records));
    }

    @GetMapping("/page")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER')")
    public ApiResponse<List<AttendanceDetailVO>> pageAttendanceRecords(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "startDate must be yyyy-MM-dd") String startDate,
            @RequestParam(required = false) @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "endDate must be yyyy-MM-dd") String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        List<AttendanceDetailDTO> records = attendanceApplicationService.pageAttendanceRecords(username, departmentId, startDate, endDate, page, size);

        // 批量获取用户名和部门ID
        List<Long> userIds = records.stream().map(AttendanceDetailDTO::getUserId).collect(Collectors.toList());
        Map<Long, String> usernameMap = userApplicationService.getUsernamesByIds(userIds);
        Map<Long, Long> departmentIdMap = userApplicationService.getUserDepartmentIds(userIds);

        // 批量获取部门名称
        List<Long> deptIds = departmentIdMap.values().stream().collect(Collectors.toList());
        Map<Long, String> departmentNameMap = new HashMap<>();
        if (!deptIds.isEmpty()) {
            var departments = departmentApplicationService.listDepartments();
            for (var dept : departments) {
                departmentNameMap.put(dept.getId().value(), dept.getName());
            }
        }

        // 使用Converter转换并填充额外信息
        List<AttendanceDetailVO> details = records.stream()
                .map(record -> {
                    AttendanceDetailVO vo = attendanceConverter.toVO(record);
                    Long userId = record.getUserId();
                    vo.setUsername(usernameMap.getOrDefault(userId, ""));
                    Long userDeptId = departmentIdMap.get(userId);
                    vo.setDepartmentName(userDeptId != null ? departmentNameMap.getOrDefault(userDeptId, "") : "");
                    return vo;
                })
                .collect(Collectors.toList());
        return ApiResponse.success(details);
    }

    @GetMapping("/count")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_DEPARTMENT_MANAGER')")
    public ApiResponse<Long> countAttendanceRecords(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "startDate must be yyyy-MM-dd") String startDate,
            @RequestParam(required = false) @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "endDate must be yyyy-MM-dd") String endDate
    ) {
        long count = attendanceApplicationService.countAttendanceRecords(username, departmentId, startDate, endDate);
        return ApiResponse.success(count);
    }
}

