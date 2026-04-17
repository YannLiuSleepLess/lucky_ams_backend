package com.example.employeeattendance.domain.aggregate;

import com.example.employeeattendance.domain.service.OvertimeDomainService;
import com.example.employeeattendance.domain.valueobject.AttendanceDate;
import com.example.employeeattendance.domain.valueobject.DepartmentId;
import com.example.employeeattendance.domain.valueobject.TimeOfDay;
import com.example.employeeattendance.domain.valueobject.UserId;

import java.time.LocalTime;
import java.util.Objects;

/**
 * 加班申请聚合根（带状态机）。
 */
public class OvertimeApplication {
    private Long id;
    private UserId userId;
    private DepartmentId departmentId;
    private AttendanceDate workDate;

    private TimeOfDay startTime;
    private TimeOfDay endTime;
    private String reason;

    private Long requestedMinutes;
    private Long approvedMinutes;

    private OvertimeState state;

    private Long lastManagerId;
    private String lastManagerOpinion;

    private Long version;

    private OvertimeApplication() {
    }

    public OvertimeApplication(Long id,
                               UserId userId,
                               DepartmentId departmentId,
                               AttendanceDate workDate,
                               TimeOfDay startTime,
                               TimeOfDay endTime,
                               Long requestedMinutes,
                               String reason) {
        this.id = Objects.requireNonNull(id, "id");
        this.userId = Objects.requireNonNull(userId, "userId");
        this.departmentId = Objects.requireNonNull(departmentId, "departmentId");
        this.workDate = Objects.requireNonNull(workDate, "workDate");
        this.startTime = Objects.requireNonNull(startTime, "startTime");
        this.endTime = Objects.requireNonNull(endTime, "endTime");
        this.requestedMinutes = Objects.requireNonNull(requestedMinutes, "requestedMinutes");
        this.reason = normalizeReason(reason);
        this.approvedMinutes = 0L;
        this.state = OvertimeState.PENDING;
        this.lastManagerId = null;
        this.lastManagerOpinion = null;
        this.version = 0L;
    }

    /**
     * 从持久化数据构造聚合（避免读取时依赖“当时的业务规则配置”）。
     */
    public static OvertimeApplication fromPersisted(Long id,
                                                    UserId userId,
                                                    DepartmentId departmentId,
                                                    AttendanceDate workDate,
                                                    TimeOfDay startTime,
                                                    TimeOfDay endTime,
                                                    Long requestedMinutes,
                                                    Long approvedMinutes,
                                                    OvertimeState state,
                                                    String reason,
                                                    Long lastManagerId,
                                                    String lastManagerOpinion,
                                                    Long version) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(userId, "userId");
        Objects.requireNonNull(departmentId, "departmentId");
        Objects.requireNonNull(workDate, "workDate");
        Objects.requireNonNull(startTime, "startTime");
        Objects.requireNonNull(endTime, "endTime");
        Objects.requireNonNull(requestedMinutes, "requestedMinutes");

        OvertimeApplication app = new OvertimeApplication(id, userId, departmentId, workDate, startTime, endTime,
                requestedMinutes, reason);
        app.approvedMinutes = approvedMinutes == null ? 0L : approvedMinutes;
        app.state = state == null ? OvertimeState.PENDING : state;
        app.lastManagerId = lastManagerId;
        app.lastManagerOpinion = lastManagerOpinion;
        app.version = version == null ? 0L : version;
        return app;
    }

    public static OvertimeApplication apply(Long id,
                                            UserId userId,
                                            DepartmentId departmentId,
                                            AttendanceDate workDate,
                                            TimeOfDay startTime,
                                            TimeOfDay endTime,
                                            String reason) {
        LocalTime start = startTime.value();
        LocalTime end = endTime.value();
        long minutes = new OvertimeDomainService().calcRequestedMinutes(start, end);
        return new OvertimeApplication(id, userId, departmentId, workDate, startTime, endTime, minutes, reason);
    }

    public void approve(Long managerId, String opinion) {
        ensureState(OvertimeState.PENDING, "approve");
        this.state = OvertimeState.APPROVED;
        this.approvedMinutes = this.requestedMinutes;
        this.lastManagerId = Objects.requireNonNull(managerId, "managerId");
        this.lastManagerOpinion = normalizeOpinion(opinion);
        this.version++;
    }

    public void reject(Long managerId, String opinion) {
        ensureState(OvertimeState.PENDING, "reject");
        this.state = OvertimeState.REJECTED;
        this.approvedMinutes = 0L;
        this.lastManagerId = Objects.requireNonNull(managerId, "managerId");
        this.lastManagerOpinion = normalizeOpinion(opinion);
        this.version++;
    }

    public void revoke(Long revokerId, String opinion) {
        ensureState(OvertimeState.PENDING, "revoke");
        this.state = OvertimeState.REVOKED;
        this.approvedMinutes = 0L;
        this.lastManagerId = Objects.requireNonNull(revokerId, "revokerId");
        this.lastManagerOpinion = normalizeOpinion(opinion);
        this.version++;
    }

    private void ensureState(OvertimeState expected, String action) {
        if (this.state != expected) {
            throw new IllegalStateException("cannot " + action + " when state=" + this.state);
        }
    }

    private String normalizeOpinion(String opinion) {
        if (opinion == null || opinion.isBlank()) {
            return null;
        }
        String v = opinion.trim();
        if (v.length() > 500) {
            throw new IllegalArgumentException("opinion too long");
        }
        return v;
    }

    public Long getId() {
        return id;
    }

    public UserId getUserId() {
        return userId;
    }

    public DepartmentId getDepartmentId() {
        return departmentId;
    }

    public AttendanceDate getWorkDate() {
        return workDate;
    }

    public TimeOfDay getStartTime() {
        return startTime;
    }

    public TimeOfDay getEndTime() {
        return endTime;
    }

    public String getReason() {
        return reason;
    }

    public Long getRequestedMinutes() {
        return requestedMinutes;
    }

    public Long getApprovedMinutes() {
        return approvedMinutes;
    }

    public OvertimeState getState() {
        return state;
    }

    public Long getLastManagerId() {
        return lastManagerId;
    }

    public String getLastManagerOpinion() {
        return lastManagerOpinion;
    }

    public Long getVersion() {
        return version;
    }

    private String normalizeReason(String reason) {
        if (reason == null) {
            return null;
        }
        String v = reason.trim();
        if (v.isBlank()) {
            return null;
        }
        if (v.length() > 500) {
            throw new IllegalArgumentException("reason too long");
        }
        return v;
    }
}

