package com.example.employeeattendance.domain.aggregate;

import com.example.employeeattendance.domain.service.AttendanceDomainService;
import com.example.employeeattendance.domain.valueobject.AttendanceDate;
import com.example.employeeattendance.domain.valueobject.TimeOfDay;
import com.example.employeeattendance.domain.valueobject.UserId;
import com.example.employeeattendance.domain.valueobject.WorkSchedule;

import java.time.LocalTime;
import java.util.Objects;

/**
 * 单日考勤记录（聚合根）。
 * <p>充血模型：迟到/早退判定逻辑都在领域层完成。</p>
 */
public class AttendanceRecord {
    private Long id; // record id
    private UserId userId;
    private AttendanceDate workDate;

    private TimeOfDay checkInTime;
    private TimeOfDay checkOutTime;

    private Integer lateMinutes;      // 迟到分钟数（0 表示未迟到）
    private Integer earlyLeaveMinutes; // 早退分钟数（0 表示未早退）

    private Long version;
    private final AttendanceDomainService attendanceDomainService;

    private AttendanceRecord() {
        this.attendanceDomainService = new AttendanceDomainService();
    }

    public AttendanceRecord(Long id, UserId userId, AttendanceDate workDate) {
        this.id = Objects.requireNonNull(id, "id");
        this.userId = Objects.requireNonNull(userId, "userId");
        this.workDate = Objects.requireNonNull(workDate, "workDate");
        this.lateMinutes = 0;
        this.earlyLeaveMinutes = 0;
        this.version = 0L;
        this.attendanceDomainService = new AttendanceDomainService();
    }

    /**
     * 从持久化数据构造聚合（避免在读取时依赖“当时的标准时间配置”）。
     */
    public static AttendanceRecord fromPersisted(Long id,
                                                 UserId userId,
                                                 AttendanceDate workDate,
                                                 TimeOfDay checkInTime,
                                                 TimeOfDay checkOutTime,
                                                 Integer lateMinutes,
                                                 Integer earlyLeaveMinutes,
                                                 Long version) {
        AttendanceRecord record = new AttendanceRecord(id, userId, workDate);
        record.checkInTime = checkInTime;
        record.checkOutTime = checkOutTime;
        record.lateMinutes = lateMinutes == null ? 0 : lateMinutes;
        record.earlyLeaveMinutes = earlyLeaveMinutes == null ? 0 : earlyLeaveMinutes;
        record.version = version == null ? 0L : version;
        return record;
    }

    public static AttendanceRecord fromPersisted(Long id,
                                                 UserId userId,
                                                 AttendanceDate workDate,
                                                 TimeOfDay checkInTime,
                                                 TimeOfDay checkOutTime,
                                                 Integer lateMinutes,
                                                 Integer earlyLeaveMinutes) {
        return fromPersisted(id, userId, workDate, checkInTime, checkOutTime, lateMinutes, earlyLeaveMinutes, 0L);
    }

    public static AttendanceRecord startCheckIn(Long id,
                                                UserId userId,
                                                AttendanceDate workDate,
                                                TimeOfDay time,
                                                WorkSchedule schedule) {
        Objects.requireNonNull(schedule, "schedule");
        AttendanceRecord record = new AttendanceRecord(id, userId, workDate);
        record.checkIn(time, schedule);
        return record;
    }

    private void checkIn(TimeOfDay time, WorkSchedule schedule) {
        if (this.checkInTime != null) {
            throw new IllegalStateException("check-in already submitted");
        }
        LocalTime actual = time.value();
        int late = attendanceDomainService.calcLateMinutes(actual, schedule);
        this.checkInTime = time;
        this.lateMinutes = late;
        this.version++;
    }

    public void completeCheckOut(TimeOfDay time, WorkSchedule schedule) {
        Objects.requireNonNull(schedule, "schedule");
        if (this.checkOutTime != null) {
            throw new IllegalStateException("check-out already submitted");
        }
        if (this.checkInTime == null) {
            throw new IllegalStateException("check-in must be submitted before check-out");
        }

        LocalTime actual = time.value();
        if (actual.isBefore(checkInTime.value())) {
            throw new IllegalArgumentException("check-out cannot be before check-in");
        }
        int early = attendanceDomainService.calcEarlyLeaveMinutes(actual, schedule);
        this.checkOutTime = time;
        this.earlyLeaveMinutes = early;
        this.version++;
    }

    public void checkInIfAbsent(TimeOfDay time, WorkSchedule schedule) {
        if (this.checkInTime == null) {
            checkIn(time, schedule);
        } else {
            throw new IllegalStateException("check-in already submitted");
        }
    }

    public Long getId() {
        return id;
    }

    public UserId getUserId() {
        return userId;
    }

    public AttendanceDate getWorkDate() {
        return workDate;
    }

    public TimeOfDay getCheckInTime() {
        return checkInTime;
    }

    public TimeOfDay getCheckOutTime() {
        return checkOutTime;
    }

    public Integer getLateMinutes() {
        return lateMinutes;
    }

    public Integer getEarlyLeaveMinutes() {
        return earlyLeaveMinutes;
    }

    public Long getVersion() {
        return version;
    }

    public boolean isCompleted() {
        return checkInTime != null && checkOutTime != null;
    }
}

