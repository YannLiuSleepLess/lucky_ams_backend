package com.example.employeeattendance.infra.persistence.mapper.converter;

import com.example.employeeattendance.domain.aggregate.OvertimeApplication;
import com.example.employeeattendance.domain.aggregate.OvertimeState;
import com.example.employeeattendance.domain.valueobject.AttendanceDate;
import com.example.employeeattendance.domain.valueobject.DepartmentId;
import com.example.employeeattendance.domain.valueobject.TimeOfDay;
import com.example.employeeattendance.domain.valueobject.UserId;
import com.example.employeeattendance.infra.persistence.dto.OvertimeApplicationDO;
import org.mapstruct.Mapper;
import org.springframework.context.annotation.Primary;

@Mapper(componentModel = "spring")
@Primary
public interface OvertimeApplicationDoConverter {
    default OvertimeApplication toDomain(OvertimeApplicationDO doObj) {
        if (doObj == null) return null;
        OvertimeState state = doObj.getState() == null ? OvertimeState.PENDING : OvertimeState.valueOf(doObj.getState());
        return OvertimeApplication.fromPersisted(
                doObj.getId(),
                UserId.of(doObj.getUserId()),
                DepartmentId.of(doObj.getDepartmentId()),
                AttendanceDate.of(doObj.getWorkDate()),
                TimeOfDay.of(doObj.getStartTime()),
                TimeOfDay.of(doObj.getEndTime()),
                doObj.getRequestedMinutes(),
                doObj.getApprovedMinutes(),
                state,
                doObj.getReason(),
                doObj.getLastManagerId(),
                doObj.getLastManagerOpinion(),
                doObj.getVersion()
        );
    }

    default OvertimeApplicationDO toDo(OvertimeApplication domain) {
        if (domain == null) return null;
        OvertimeApplicationDO d = new OvertimeApplicationDO();
        d.setId(domain.getId());
        d.setUserId(domain.getUserId().value());
        d.setDepartmentId(domain.getDepartmentId().value());
        d.setWorkDate(domain.getWorkDate().value());
        d.setStartTime(domain.getStartTime().value());
        d.setEndTime(domain.getEndTime().value());
        d.setRequestedMinutes(domain.getRequestedMinutes());
        d.setApprovedMinutes(domain.getApprovedMinutes());
        d.setState(domain.getState().name());
        d.setReason(domain.getReason());
        d.setLastManagerId(domain.getLastManagerId());
        d.setLastManagerOpinion(domain.getLastManagerOpinion());
        d.setVersion(domain.getVersion());
        return d;
    }
}

