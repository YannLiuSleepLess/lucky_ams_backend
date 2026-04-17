package com.example.employeeattendance.api.mapper;

import com.example.employeeattendance.api.vo.DepartmentVO;
import com.example.employeeattendance.domain.aggregate.Department;
import com.example.employeeattendance.domain.valueobject.DepartmentId;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {
    @Mapping(target = "id", source = "id.value")
    DepartmentVO toVO(Department department);

    default Long map(DepartmentId departmentId) {
        return departmentId != null ? departmentId.value() : null;
    }
}

