package com.example.employeeattendance.domain.repository;

import com.example.employeeattendance.domain.aggregate.AttendanceRecord;
import com.example.employeeattendance.domain.valueobject.AttendanceDate;
import com.example.employeeattendance.domain.valueobject.MonthlyAttendanceStats;
import com.example.employeeattendance.domain.valueobject.UserId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository {
    Optional<AttendanceRecord> findByUserIdAndDate(UserId userId, AttendanceDate date);

    void save(AttendanceRecord record);

    void update(AttendanceRecord record);

    /**
     * 查询按月统计聚合结果（可由 infra 直接 SQL 聚合返回）。
     */
    MonthlyAttendanceStats monthlyStatsForUser(UserId userId, String monthKey, LocalDate startInclusive, LocalDate endExclusive);

    List<AttendanceRecord> listByUserIdAndWorkDateBetween(UserId userId, LocalDate startInclusive, LocalDate endExclusive, Integer page, Integer size);

    /**
     * 按条件分页查询考勤记录
     *
     * @param username     员工用户名（模糊查询）
     * @param departmentId 部门id
     * @param startDate    开始日期
     * @param endDate      结束日期
     * @param page         页码，从1开始
     * @param size         每页大小
     * @return 考勤记录列表
     */
    List<AttendanceRecord> pageAttendanceRecords(String username, Long departmentId, LocalDate startDate, LocalDate endDate, Integer page, Integer size);

    /**
     * 按条件查询考勤记录总数
     *
     * @param username     员工用户名（模糊查询）
     * @param departmentId 部门id
     * @param startDate    开始日期
     * @param endDate      结束日期
     * @return 考勤记录总数
     */
    long countAttendanceRecords(String username, Long departmentId, LocalDate startDate, LocalDate endDate);
}

