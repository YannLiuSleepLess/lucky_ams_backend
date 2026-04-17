package com.example.employeeattendance.infra.persistence.mapper.converter;

import com.example.employeeattendance.domain.aggregate.Department;
import com.example.employeeattendance.domain.valueobject.DepartmentId;
import com.example.employeeattendance.domain.valueobject.UserId;
import com.example.employeeattendance.infra.persistence.dto.DepartmentDO;
import org.mapstruct.Mapper;
import org.springframework.context.annotation.Primary;

@Mapper(componentModel = "spring")
@Primary
public interface DepartmentDoConverter {
    default Department toDomain(DepartmentDO doObj) {
        if (doObj == null) return null;
        Department dept = Department.of(DepartmentId.of(doObj.getId()), doObj.getName(), doObj.getDescription());
        if (doObj.getManagerId() != null) {
            dept.setManager(UserId.of(doObj.getManagerId()));
        }
        // version
        // Department doesn't expose setter; for this demo we ignore version.
        return dept;
    }

    default DepartmentDO toDo(Department domain) {
        if (domain == null) return null;
        DepartmentDO d = new DepartmentDO();
        d.setId(domain.getId().value());
        d.setName(domain.getName());
        d.setDescription(domain.getDescription());
        if (domain.getManagerId() != null) {
            d.setManagerId(domain.getManagerId().value());
        }
        d.setVersion(domain.getVersion());
        return d;
    }
}

