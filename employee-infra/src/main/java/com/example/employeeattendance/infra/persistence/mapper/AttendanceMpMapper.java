package com.example.employeeattendance.infra.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.employeeattendance.infra.persistence.dto.AttendanceRecordDO;
import com.example.employeeattendance.infra.persistence.dto.MonthlyAttendanceStatsAgg;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface AttendanceMpMapper extends BaseMapper<AttendanceRecordDO> {

    @Select("""
                SELECT
                    COUNT(*) AS workDays,
                    SUM(CASE WHEN late_minutes > 0 THEN 1 ELSE 0 END) AS lateDays,
                    SUM(CASE WHEN early_leave_minutes > 0 THEN 1 ELSE 0 END) AS earlyLeaveDays,
                    COALESCE(SUM(late_minutes),0) AS totalLateMinutes,
                    COALESCE(SUM(early_leave_minutes),0) AS totalEarlyLeaveMinutes
                FROM attendance_record
                WHERE user_id = #{userId}
                  AND work_date >= #{startInclusive}
                  AND work_date < #{endExclusive}
            """)
    MonthlyAttendanceStatsAgg monthlyStatsForUser(@Param("userId") Long userId,
                                                  @Param("startInclusive") LocalDate startInclusive,
                                                  @Param("endExclusive") LocalDate endExclusive);

    @Select("""
                SELECT * FROM attendance_record
                WHERE user_id = #{userId}
                  AND work_date >= #{startInclusive}
                  AND work_date < #{endExclusive}
                ORDER BY work_date ASC, id DESC
                LIMIT #{offset}, #{size}
            """)
    List<AttendanceRecordDO> listByUserIdAndWorkDateBetween(@Param("userId") Long userId,
                                                            @Param("startInclusive") LocalDate startInclusive,
                                                            @Param("endExclusive") LocalDate endExclusive,
                                                            @Param("offset") Integer offset,
                                                            @Param("size") Integer size);

    @Select("select * from attendance_record where user_id = #{userId} and work_date = #{workDate} limit 1")
    AttendanceRecordDO selectByUserIdAndDate(@Param("userId") Long userId, @Param("workDate") LocalDate workDate);

    // ====================== XML映射文件方式 ======================
    // 以下方法的SQL定义在 resources/mapper/AttendanceMpMapper.xml 中

    List<AttendanceRecordDO> pageAttendanceRecords(@Param("username") String username,
                                                   @Param("departmentId") Long departmentId,
                                                   @Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate,
                                                   @Param("offset") Integer offset,
                                                   @Param("size") Integer size);

    long countAttendanceRecords(@Param("username") String username,
                                @Param("departmentId") Long departmentId,
                                @Param("startDate") LocalDate startDate,
                                @Param("endDate") LocalDate endDate);
}