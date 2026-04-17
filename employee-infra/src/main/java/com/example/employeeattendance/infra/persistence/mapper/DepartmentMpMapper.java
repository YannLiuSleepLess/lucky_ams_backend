package com.example.employeeattendance.infra.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.employeeattendance.infra.persistence.dto.DepartmentDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DepartmentMpMapper extends BaseMapper<DepartmentDO> {
    @Select("select * from employee_department order by id desc")
    List<DepartmentDO> selectAll();
}

