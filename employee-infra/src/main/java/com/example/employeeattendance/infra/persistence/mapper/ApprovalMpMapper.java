package com.example.employeeattendance.infra.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.employeeattendance.infra.persistence.dto.ApprovalRecordDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ApprovalMpMapper extends BaseMapper<ApprovalRecordDO> {
    @Select("select * from approval_record where id = #{id} limit 1")
    ApprovalRecordDO selectById(@Param("id") Long id);

    @Select("""
                SELECT * FROM approval_record
                WHERE overtime_application_id = #{overtimeApplicationId}
                ORDER BY created_at DESC, id DESC
            """)
    List<ApprovalRecordDO> listByOvertimeId(@Param("overtimeApplicationId") Long overtimeApplicationId);
}

