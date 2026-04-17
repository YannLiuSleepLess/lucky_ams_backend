package com.example.employeeattendance.infra.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.employeeattendance.infra.persistence.dto.OvertimeApplicationDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface OvertimeMpMapper extends BaseMapper<OvertimeApplicationDO> {

    @Select("select * from overtime_application where id = #{id} limit 1")
    OvertimeApplicationDO selectById(@Param("id") Long id);

    @Select("""
                SELECT * FROM overtime_application
                WHERE user_id = #{userId}
                  AND work_date = #{workDate}
                LIMIT 1
            """)
    OvertimeApplicationDO selectByUserIdAndWorkDate(@Param("userId") Long userId,
                                                    @Param("workDate") LocalDate workDate);

    @Select("""
                SELECT * FROM overtime_application
                WHERE user_id = #{userId}
                  AND work_date >= #{startInclusive}
                  AND work_date < #{endExclusive}
                ORDER BY created_at DESC, id DESC
            """)
    List<OvertimeApplicationDO> listByUserIdAndMonth(@Param("userId") Long userId,
                                                     @Param("startInclusive") LocalDate startInclusive,
                                                     @Param("endExclusive") LocalDate endExclusive);

    @Select("""
                SELECT * FROM overtime_application
                WHERE department_id = #{departmentId}
                  AND work_date >= #{startInclusive}
                  AND work_date < #{endExclusive}
                ORDER BY created_at DESC, id DESC
            """)
    List<OvertimeApplicationDO> listByDepartmentIdAndMonth(@Param("departmentId") Long departmentId,
                                                           @Param("startInclusive") LocalDate startInclusive,
                                                           @Param("endExclusive") LocalDate endExclusive);

    // ====================== XML映射文件方式 ======================
    // 以下方法的SQL定义在 resources/mapper/OvertimeMpMapper.xml 中

    List<OvertimeApplicationDO> pageByDepartmentIdAndConditions(@Param("departmentId") Long departmentId,
                                                                @Param("yearMonth") String yearMonth,
                                                                @Param("state") String state,
                                                                @Param("offset") Integer offset,
                                                                @Param("size") Integer size);

    long countByDepartmentIdAndConditions(@Param("departmentId") Long departmentId,
                                          @Param("yearMonth") String yearMonth,
                                          @Param("state") String state);

    List<OvertimeApplicationDO> pageByConditions(@Param("username") String username,
                                                 @Param("departmentId") Long departmentId,
                                                 @Param("state") String state,
                                                 @Param("startDate") LocalDate startDate,
                                                 @Param("endDate") LocalDate endDate,
                                                 @Param("offset") Integer offset,
                                                 @Param("size") Integer size);

    long countByConditions(@Param("username") String username,
                           @Param("departmentId") Long departmentId,
                           @Param("state") String state,
                           @Param("startDate") LocalDate startDate,
                           @Param("endDate") LocalDate endDate);
}