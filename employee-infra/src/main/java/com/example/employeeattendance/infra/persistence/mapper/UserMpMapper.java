package com.example.employeeattendance.infra.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.employeeattendance.infra.persistence.dto.UserDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface UserMpMapper extends BaseMapper<UserDO> {
    @Select("select * from employee_user where username = #{username} limit 1")
    UserDO selectByUsername(@Param("username") String username);

    @Select("select * from employee_user order by id desc limit #{offset}, #{size}")
    List<UserDO> selectPageUsers(@Param("offset") int offset, @Param("size") int size);

    @Select("select count(*) from employee_user")
    long countUsers();

    // ====================== XML映射文件方式 ======================
    // 以下方法的SQL定义在 resources/mapper/UserMpMapper.xml 中

    List<UserDO> selectByIds(@Param("ids") List<Long> ids);

    List<UserDO> selectPageUsersByConditions(@Param("username") String username,
                                            @Param("departmentId") Long departmentId,
                                            @Param("role") String role,
                                            @Param("offset") int offset,
                                            @Param("size") int size);

    long countUsersByConditions(@Param("username") String username,
                               @Param("departmentId") Long departmentId,
                               @Param("role") String role);
}