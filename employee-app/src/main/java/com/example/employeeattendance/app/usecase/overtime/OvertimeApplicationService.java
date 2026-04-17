package com.example.employeeattendance.app.usecase.overtime;

import com.example.employeeattendance.common.api.ResultCode;
import com.example.employeeattendance.common.constants.Roles;
import com.example.employeeattendance.common.exception.BusinessException;
import com.example.employeeattendance.common.security.CurrentUser;
import com.example.employeeattendance.common.security.CurrentUserProvider;
import com.example.employeeattendance.common.util.IdGenerator;
import com.example.employeeattendance.domain.aggregate.ApprovalDecision;
import com.example.employeeattendance.domain.aggregate.ApprovalRecord;
import com.example.employeeattendance.domain.aggregate.OvertimeApplication;
import com.example.employeeattendance.domain.aggregate.OvertimeState;
import com.example.employeeattendance.domain.repository.ApprovalRepository;
import com.example.employeeattendance.domain.repository.OvertimeRepository;
import com.example.employeeattendance.domain.valueobject.AttendanceDate;
import com.example.employeeattendance.domain.valueobject.DepartmentId;
import com.example.employeeattendance.domain.valueobject.TimeOfDay;
import com.example.employeeattendance.domain.valueobject.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

@Service
public class OvertimeApplicationService {
    private final OvertimeRepository overtimeRepository;
    private final ApprovalRepository approvalRepository;
    private final CurrentUserProvider currentUserProvider;

    public OvertimeApplicationService(OvertimeRepository overtimeRepository,
                                      ApprovalRepository approvalRepository,
                                      CurrentUserProvider currentUserProvider) {
        this.overtimeRepository = overtimeRepository;
        this.approvalRepository = approvalRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public Long applyOvertime(LocalDate workDate, LocalTime startTime, LocalTime endTime, String reason) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        if (currentUser.departmentId() == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "user has no department");
        }

        UserId userId = UserId.of(currentUser.userId());
        DepartmentId depId = DepartmentId.of(currentUser.departmentId());
        AttendanceDate date = AttendanceDate.of(workDate);

        // 简化演示：同一天仅允许一条加班申请
        if (overtimeRepository.findByUserIdAndWorkDate(userId, date).isPresent()) {
            throw new BusinessException(ResultCode.OVERTIME_ALREADY_PROCESSED);
        }

        long id = IdGenerator.nextId();
        OvertimeApplication overtime = OvertimeApplication.apply(
                id,
                userId,
                depId,
                date,
                TimeOfDay.of(startTime),
                TimeOfDay.of(endTime),
                reason
        );
        overtimeRepository.save(overtime);
        return id;
    }

    @Transactional
    public void approve(Long overtimeId, String opinion) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        requireManagerOrAdmin(currentUser);

        OvertimeApplication overtime = overtimeRepository.findById(overtimeId)
                .orElseThrow(() -> new BusinessException(ResultCode.OVERTIME_NOT_FOUND));
        ensureManagerCanProcess(currentUser, overtime);
        if (overtime.getState() != OvertimeState.PENDING) {
            throw new BusinessException(ResultCode.OVERTIME_ALREADY_PROCESSED);
        }

        overtime.approve(currentUser.userId(), opinion);
        overtimeRepository.update(overtime);

        long approvalId = IdGenerator.nextId();
        approvalRepository.save(ApprovalRecord.of(
                approvalId,
                overtime.getId(),
                currentUser.userId(),
                ApprovalDecision.APPROVED,
                opinion
        ));
    }

    @Transactional
    public void reject(Long overtimeId, String opinion) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        requireManagerOrAdmin(currentUser);

        OvertimeApplication overtime = overtimeRepository.findById(overtimeId)
                .orElseThrow(() -> new BusinessException(ResultCode.OVERTIME_NOT_FOUND));
        ensureManagerCanProcess(currentUser, overtime);
        if (overtime.getState() != OvertimeState.PENDING) {
            throw new BusinessException(ResultCode.OVERTIME_ALREADY_PROCESSED);
        }

        overtime.reject(currentUser.userId(), opinion);
        overtimeRepository.update(overtime);

        long approvalId = IdGenerator.nextId();
        approvalRepository.save(ApprovalRecord.of(
                approvalId,
                overtime.getId(),
                currentUser.userId(),
                ApprovalDecision.REJECTED,
                opinion
        ));
    }

    @Transactional
    public void revoke(Long overtimeId, String opinion) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        OvertimeApplication overtime = overtimeRepository.findById(overtimeId)
                .orElseThrow(() -> new BusinessException(ResultCode.OVERTIME_NOT_FOUND));
        if (!Objects.equals(overtime.getUserId().value(), currentUser.userId())) {
            throw new BusinessException(ResultCode.APPROVAL_NOT_ALLOWED);
        }
        if (overtime.getState() != OvertimeState.PENDING) {
            throw new BusinessException(ResultCode.OVERTIME_ALREADY_PROCESSED);
        }

        overtime.revoke(currentUser.userId(), opinion);
        overtimeRepository.update(overtime);

        long approvalId = IdGenerator.nextId();
        approvalRepository.save(ApprovalRecord.of(
                approvalId,
                overtime.getId(),
                currentUser.userId(),
                ApprovalDecision.REVOKED,
                opinion
        ));
    }

    @Transactional(readOnly = true)
    public List<OvertimeApplication> listMyOvertimes(String monthKey) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        var range = parseMonthKey(monthKey);
        return overtimeRepository.listByUserIdAndMonth(
                UserId.of(currentUser.userId()),
                monthKey,
                range.startInclusive,
                range.endExclusive
        );
    }

    @Transactional(readOnly = true)
    public List<OvertimeApplication> listDepartmentOvertimes(String monthKey) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        requireManagerOrAdmin(currentUser);
        if (currentUser.departmentId() == null) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        var range = parseMonthKey(monthKey);
        return overtimeRepository.listByDepartmentIdAndMonth(
                DepartmentId.of(currentUser.departmentId()),
                monthKey,
                range.startInclusive,
                range.endExclusive
        );
    }

    @Transactional(readOnly = true)
    public List<OvertimeApplication> pageDepartmentOvertimes(String yearMonth, String state, Integer page, Integer size) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        requireManagerOrAdmin(currentUser);
        if (currentUser.departmentId() == null) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        return overtimeRepository.pageByDepartmentIdAndConditions(
                DepartmentId.of(currentUser.departmentId()),
                yearMonth,
                state,
                page,
                size
        );
    }

    @Transactional(readOnly = true)
    public long countDepartmentOvertimes(String yearMonth, String state) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        requireManagerOrAdmin(currentUser);
        if (currentUser.departmentId() == null) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        return overtimeRepository.countByDepartmentIdAndConditions(
                DepartmentId.of(currentUser.departmentId()),
                yearMonth,
                state
        );
    }

    @Transactional(readOnly = true)
    public List<OvertimeApplication> pageOvertimes(String username, Long departmentId, String state,
                                                   LocalDate startDate, LocalDate endDate, Integer page, Integer size) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        requireAdmin(currentUser); // 只有管理员可以使用这个全局查询
        DepartmentId deptId = departmentId != null ? DepartmentId.of(departmentId) : null;
        return overtimeRepository.pageByConditions(username, deptId, state, startDate, endDate, page, size);
    }

    @Transactional(readOnly = true)
    public long countOvertimes(String username, Long departmentId, String state,
                               LocalDate startDate, LocalDate endDate) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        requireAdmin(currentUser); // 只有管理员可以使用这个全局查询
        DepartmentId deptId = departmentId != null ? DepartmentId.of(departmentId) : null;
        return overtimeRepository.countByConditions(username, deptId, state, startDate, endDate);
    }

    private void requireAdmin(CurrentUser currentUser) {
        if (!currentUser.roles().contains(Roles.ADMIN)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
    }

    @Transactional(readOnly = true)
    public List<ApprovalRecord> listApprovalsByOvertime(Long overtimeId) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        // 权限简化：管理员/经理/本人可见；更细粒度可继续扩展
        OvertimeApplication overtime = overtimeRepository.findById(overtimeId)
                .orElseThrow(() -> new BusinessException(ResultCode.OVERTIME_NOT_FOUND));
        boolean isAdmin = currentUser.roles() != null && currentUser.roles().contains(Roles.ADMIN);
        boolean isManager = currentUser.roles() != null && currentUser.roles().contains(Roles.DEPARTMENT_MANAGER);
        boolean isOwner = Objects.equals(overtime.getUserId().value(), currentUser.userId());
        boolean isDeptManager = isManager && currentUser.departmentId() != null &&
                Objects.equals(overtime.getDepartmentId().value(), currentUser.departmentId());
        if (!(isAdmin || isOwner || isDeptManager)) {
            throw new BusinessException(ResultCode.APPROVAL_NOT_ALLOWED);
        }

        return approvalRepository.listByOvertimeId(overtimeId);
    }

    private void requireManagerOrAdmin(CurrentUser currentUser) {
        if (currentUser == null || currentUser.roles() == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        boolean ok = currentUser.roles().contains(Roles.ADMIN) || currentUser.roles().contains(Roles.DEPARTMENT_MANAGER);
        if (!ok) {
            throw new BusinessException(ResultCode.APPROVAL_NOT_ALLOWED);
        }
    }

    private void ensureManagerCanProcess(CurrentUser currentUser, OvertimeApplication overtime) {
        if (currentUser.roles() != null && currentUser.roles().contains(Roles.DEPARTMENT_MANAGER)) {
            if (currentUser.departmentId() == null ||
                    overtime.getDepartmentId() == null ||
                    !Objects.equals(overtime.getDepartmentId().value(), currentUser.departmentId())) {
                throw new BusinessException(ResultCode.APPROVAL_NOT_ALLOWED);
            }
        }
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
        LocalDate startInclusive = LocalDate.of(year, month, 1);
        LocalDate endExclusive = startInclusive.plusMonths(1);
        return new MonthParse(startInclusive, endExclusive);
    }

    private record MonthParse(LocalDate startInclusive, LocalDate endExclusive) {
    }
}

