package com.example.employeeattendance.api.mapper;

import com.example.employeeattendance.api.vo.UserVO;
import com.example.employeeattendance.domain.aggregate.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "id", expression = "java(user.getId().value())")
    @Mapping(target = "role", expression = "java(user.getRole().name())")
    UserVO toVO(User user);
}

