package com.example.employeeattendance.infra.persistence.mapper.converter;

import com.example.employeeattendance.domain.aggregate.AttendanceRecord;
import com.example.employeeattendance.domain.valueobject.AttendanceDate;
import com.example.employeeattendance.domain.valueobject.TimeOfDay;
import com.example.employeeattendance.domain.valueobject.UserId;
import com.example.employeeattendance.infra.persistence.dto.AttendanceRecordDO;
import org.mapstruct.Mapper;
import org.springframework.context.annotation.Primary;

@Mapper(componentModel = "spring")
@Primary
public interface AttendanceRecordDoConverter {
    default AttendanceRecord toDomain(AttendanceRecordDO doObj) {
        if (doObj == null) return null;
        return AttendanceRecord.fromPersisted(
                doObj.getId(),
                UserId.of(doObj.getUserId()),
                AttendanceDate.of(doObj.getWorkDate()),
                doObj.getCheckInTime() == null ? null : TimeOfDay.of(doObj.getCheckInTime()),
                doObj.getCheckOutTime() == null ? null : TimeOfDay.of(doObj.getCheckOutTime()),
                doObj.getLateMinutes(),
                doObj.getEarlyLeaveMinutes(),
                doObj.getVersion()
        );
    }

    default AttendanceRecordDO toDo(AttendanceRecord domain) {
        if (domain == null) return null;
        AttendanceRecordDO d = new AttendanceRecordDO();
        d.setId(domain.getId());
        d.setUserId(domain.getUserId().value());
        d.setWorkDate(domain.getWorkDate().value());
        d.setCheckInTime(domain.getCheckInTime() == null ? null : domain.getCheckInTime().value());
        d.setCheckOutTime(domain.getCheckOutTime() == null ? null : domain.getCheckOutTime().value());
        d.setLateMinutes(domain.getLateMinutes());
        d.setEarlyLeaveMinutes(domain.getEarlyLeaveMinutes());
        d.setVersion(domain.getVersion());
        return d;
    }
}

