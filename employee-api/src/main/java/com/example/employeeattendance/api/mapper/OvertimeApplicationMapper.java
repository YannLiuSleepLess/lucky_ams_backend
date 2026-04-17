package com.example.employeeattendance.api.mapper;

import com.example.employeeattendance.api.vo.OvertimeApplicationVO;
import com.example.employeeattendance.domain.aggregate.OvertimeApplication;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OvertimeApplicationMapper {
    @Mapping(target = "id", expression = "java(app.getId())")
    @Mapping(target = "userId", expression = "java(app.getUserId().value())")
    @Mapping(target = "departmentId", expression = "java(app.getDepartmentId().value())")
    @Mapping(target = "departmentName", constant = "")
    @Mapping(target = "workDate", expression = "java(app.getWorkDate().value())")
    @Mapping(target = "startTime", expression = "java(app.getStartTime().value())")
    @Mapping(target = "endTime", expression = "java(app.getEndTime().value())")
    @Mapping(target = "requestedMinutes", expression = "java(app.getRequestedMinutes())")
    @Mapping(target = "approvedMinutes", expression = "java(app.getApprovedMinutes())")
    @Mapping(target = "state", expression = "java(app.getState().name())")
    @Mapping(target = "reason", expression = "java(app.getReason())")
    @Mapping(target = "lastManagerOpinion", expression = "java(app.getLastManagerOpinion())")
    OvertimeApplicationVO toVO(OvertimeApplication app);
}

