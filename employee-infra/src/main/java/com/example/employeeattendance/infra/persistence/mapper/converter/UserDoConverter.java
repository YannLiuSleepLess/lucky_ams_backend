package com.example.employeeattendance.infra.persistence.mapper.converter;

import com.example.employeeattendance.domain.aggregate.User;
import com.example.employeeattendance.domain.entity.UserRole;
import com.example.employeeattendance.domain.valueobject.DepartmentId;
import com.example.employeeattendance.domain.valueobject.UserId;
import com.example.employeeattendance.infra.persistence.dto.UserDO;
import org.mapstruct.Mapper;
import org.springframework.context.annotation.Primary;

@Mapper(componentModel = "spring")
@Primary
public interface UserDoConverter {
    default User toDomain(UserDO doObj) {
        if (doObj == null) {
            return null;
        }
        return User.of(
                UserId.of(doObj.getId()),
                doObj.getUsername(),
                doObj.getPasswordHash(),
                UserRole.valueOf(doObj.getRole()),
                doObj.getDepartmentId() == null ? null : DepartmentId.of(doObj.getDepartmentId())
        );
    }

    default UserDO toDo(User domain) {
        if (domain == null) {
            return null;
        }
        UserDO d = new UserDO();
        d.setId(domain.getId().value());
        d.setUsername(domain.getUsername());
        d.setPasswordHash(domain.getPasswordHash());
        d.setRole(domain.getRole().name());
        d.setDepartmentId(domain.getDepartmentId() == null ? null : domain.getDepartmentId().value());
        d.setVersion(domain.getVersion());
        return d;
    }
}

