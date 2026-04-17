package com.example.employeeattendance.domain.repository;

import com.example.employeeattendance.domain.aggregate.OvertimeApplication;
import com.example.employeeattendance.domain.valueobject.AttendanceDate;
import com.example.employeeattendance.domain.valueobject.DepartmentId;
import com.example.employeeattendance.domain.valueobject.UserId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface OvertimeRepository {
    Optional<OvertimeApplication> findById(Long overtimeApplicationId);

    Optional<OvertimeApplication> findByUserIdAndWorkDate(UserId userId, AttendanceDate workDate);

    void save(OvertimeApplication overtimeApplication);

    void update(OvertimeApplication overtimeApplication);

    List<OvertimeApplication> listByUserIdAndMonth(UserId userId, String monthKey,
                                                   LocalDate startInclusive, LocalDate endExclusive);

    List<OvertimeApplication> listByDepartmentIdAndMonth(DepartmentId departmentId, String monthKey,
                                                         LocalDate startInclusive, LocalDate endExclusive);

    /**
     * 分页查询部门加班申请（支持年月和状态筛选）
     *
     * @param departmentId 部门ID
     * @param yearMonth    年月（格式：yyyy-MM）
     * @param state        状态（可选）
     * @param page         页码（从1开始）
     * @param size         每页大小
     * @return 加班申请列表
     */
    List<OvertimeApplication> pageByDepartmentIdAndConditions(DepartmentId departmentId, String yearMonth,
                                                              String state, Integer page, Integer size);

    /**
     * 统计部门加班申请数量（支持年月和状态筛选）
     *
     * @param departmentId 部门ID
     * @param yearMonth    年月（格式：yyyy-MM）
     * @param state        状态（可选）
     * @return 数量
     */
    long countByDepartmentIdAndConditions(DepartmentId departmentId, String yearMonth, String state);

    /**
     * 分页查询加班审批记录（支持多条件筛选）
     *
     * @param username     员工用户名（模糊查询）
     * @param departmentId 部门ID（可选）
     * @param state        状态（可选）
     * @param startDate    开始日期（可选）
     * @param endDate      结束日期（可选）
     * @param page         页码（从1开始）
     * @param size         每页大小
     * @return 加班申请列表
     */
    List<OvertimeApplication> pageByConditions(String username, DepartmentId departmentId, String state,
                                               LocalDate startDate, LocalDate endDate, Integer page, Integer size);

    /**
     * 统计加班审批记录数量（支持多条件筛选）
     *
     * @param username     员工用户名（模糊查询）
     * @param departmentId 部门ID（可选）
     * @param state        状态（可选）
     * @param startDate    开始日期（可选）
     * @param endDate      结束日期（可选）
     * @return 数量
     */
    long countByConditions(String username, DepartmentId departmentId, String state,
                           LocalDate startDate, LocalDate endDate);
}

