package com.example.employeeattendance.app.usecase.attendance;

import com.example.employeeattendance.app.usecase.attendance.dto.AttendanceDetailDTO;
import com.example.employeeattendance.app.usecase.attendance.dto.MonthlyAttendanceStatsDTO;
import com.example.employeeattendance.common.api.ResultCode;
import com.example.employeeattendance.common.constants.Roles;
import com.example.employeeattendance.common.exception.BusinessException;
import com.example.employeeattendance.common.security.CurrentUser;
import com.example.employeeattendance.common.security.CurrentUserProvider;
import com.example.employeeattendance.common.util.IdGenerator;
import com.example.employeeattendance.domain.aggregate.AttendanceRecord;
import com.example.employeeattendance.domain.repository.AttendanceRepository;
import com.example.employeeattendance.domain.repository.UserRepository;
import com.example.employeeattendance.domain.valueobject.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class AttendanceApplicationService {
    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;
    private final WorkSchedule workSchedule;

    public AttendanceApplicationService(AttendanceRepository attendanceRepository,
                                        UserRepository userRepository,
                                        CurrentUserProvider currentUserProvider,
                                        WorkSchedule workSchedule) {
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
        this.currentUserProvider = currentUserProvider;
        this.workSchedule = workSchedule;
    }

    @Transactional
    public void clockIn(LocalDate workDate, LocalTime checkInTime) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        UserId userId = UserId.of(currentUser.userId());
        AttendanceDate date = AttendanceDate.of(workDate);
        TimeOfDay time = TimeOfDay.of(checkInTime);

        var existing = attendanceRepository.findByUserIdAndDate(userId, date);
        if (existing.isPresent()) {
            AttendanceRecord record = existing.get();
            if (record.getCheckInTime() != null) {
                throw new BusinessException(ResultCode.DUPLICATE_CHECKIN);
            }
            record.checkInIfAbsent(time, workSchedule);
            attendanceRepository.update(record);
        } else {
            long id = IdGenerator.nextId();
            AttendanceRecord record = AttendanceRecord.startCheckIn(id, userId, date, time, workSchedule);
            attendanceRepository.save(record);
        }
    }

    @Transactional
    public void clockOut(LocalDate workDate, LocalTime checkOutTime) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        UserId userId = UserId.of(currentUser.userId());
        AttendanceDate date = AttendanceDate.of(workDate);
        TimeOfDay time = TimeOfDay.of(checkOutTime);

        var existing = attendanceRepository.findByUserIdAndDate(userId, date);
        if (existing.isEmpty()) {
            throw new BusinessException(ResultCode.ATTENDANCE_RECORD_NOT_FOUND);
        }

        AttendanceRecord record = existing.get();
        if (record.getCheckOutTime() != null) {
            throw new BusinessException(ResultCode.DUPLICATE_CHECKOUT);
        }
        record.completeCheckOut(time, workSchedule);
        attendanceRepository.update(record);
    }

    @Transactional(readOnly = true)
    public MonthlyAttendanceStatsDTO monthlyStatsForSelf(String monthKey) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return monthlyStatsForUser(currentUser.userId(), monthKey);
    }

    @Transactional(readOnly = true)
    public MonthlyAttendanceStatsDTO monthlyStatsForUser(Long userId, String monthKey) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 权限：管理员可以看所有；部门经理可以看本部门；员工只能看自己
        boolean isSelf = Objects.equals(currentUser.userId(), userId);
        if (!isSelf) {
            Boolean isAdmin = currentUser.roles() != null && currentUser.roles().contains(Roles.ADMIN);
            Boolean isManager = currentUser.roles() != null && currentUser.roles().contains(Roles.DEPARTMENT_MANAGER);
            if (!(isAdmin || isManager)) {
                throw new BusinessException(ResultCode.FORBIDDEN);
            }

            if (isManager) {
                var targetUser = this.userRepository.findById(UserId.of(userId))
                        .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));
                if (targetUser.getDepartmentId() == null || currentUser.departmentId() == null ||
                        !Objects.equals(targetUser.getDepartmentId().value(), currentUser.departmentId())) {
                    throw new BusinessException(ResultCode.FORBIDDEN);
                }
            }
        }

        var startEnd = parseMonthKey(monthKey);
        MonthlyAttendanceStats stats = attendanceRepository.monthlyStatsForUser(UserId.of(userId), monthKey, startEnd.start, startEnd.endExclusive);
        return convertToDTO(stats);
    }

    @Transactional(readOnly = true)
    public List<AttendanceDetailDTO> getMonthlyDetailsForSelf(String startDate, String endDate, Integer page, Integer size) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate).plusDays(1); // 结束日期加1，因为查询条件是 < 结束日期

        List<AttendanceRecord> records = attendanceRepository.listByUserIdAndWorkDateBetween(UserId.of(currentUser.userId()), start, end, page, size);
        return records.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private MonthParse parseMonthKey(String monthKey) {
        if (monthKey == null || !monthKey.contains("-")) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "monthKey must be yyyy-MM");
        }
        String[] parts = monthKey.split("-");
        if (parts.length != 2) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "monthKey must be yyyy-MM");
        }
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate endExclusive = start.plusMonths(1);
        return new MonthParse(start, endExclusive);
    }

    private record MonthParse(LocalDate start, LocalDate endExclusive) {
    }

    private MonthlyAttendanceStatsDTO convertToDTO(MonthlyAttendanceStats stats) {
        return new MonthlyAttendanceStatsDTO(
                stats.monthKey(),
                stats.workDays(),
                stats.lateDays(),
                stats.earlyLeaveDays(),
                stats.totalLateMinutes(),
                stats.totalEarlyLeaveMinutes()
        );
    }

    private AttendanceDetailDTO convertToDTO(AttendanceRecord record) {
        return new AttendanceDetailDTO(
                record.getId(),
                record.getUserId().value(),
                record.getWorkDate().value(),
                record.getCheckInTime() != null ? record.getCheckInTime().value() : null,
                record.getCheckOutTime() != null ? record.getCheckOutTime().value() : null,
                record.getLateMinutes(),
                record.getEarlyLeaveMinutes()
        );
    }

    @Transactional(readOnly = true)
    public List<AttendanceDetailDTO> pageAttendanceRecords(String username, Long departmentId, String startDate, String endDate, Integer page, Integer size) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 权限：管理员可以查看所有，部门经理只能查看本部门
        if (!currentUser.roles().contains(Roles.ADMIN) && !currentUser.roles().contains(Roles.DEPARTMENT_MANAGER)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 如果是部门经理，只能查看本部门
        if (currentUser.roles().contains(Roles.DEPARTMENT_MANAGER) && currentUser.departmentId() != null) {
            departmentId = currentUser.departmentId();
        }

        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;

        List<AttendanceRecord> records = attendanceRepository.pageAttendanceRecords(username, departmentId, start, end, page, size);
        return records.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public long countAttendanceRecords(String username, Long departmentId, String startDate, String endDate) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 权限：管理员可以查看所有，部门经理只能查看本部门
        if (!currentUser.roles().contains(Roles.ADMIN) && !currentUser.roles().contains(Roles.DEPARTMENT_MANAGER)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 如果是部门经理，只能查看本部门
        if (currentUser.roles().contains(Roles.DEPARTMENT_MANAGER) && currentUser.departmentId() != null) {
            departmentId = currentUser.departmentId();
        }

        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;

        return attendanceRepository.countAttendanceRecords(username, departmentId, start, end);
    }
}

