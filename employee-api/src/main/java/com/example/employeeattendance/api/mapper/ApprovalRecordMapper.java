package com.example.employeeattendance.api.mapper;

import com.example.employeeattendance.api.vo.ApprovalRecordVO;
import com.example.employeeattendance.domain.aggregate.ApprovalRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ApprovalRecordMapper {
    @Mapping(target = "overtimeApplicationId", expression = "java(r.getOvertimeApplicationId())")
    @Mapping(target = "managerId", expression = "java(r.getManagerId())")
    @Mapping(target = "decision", expression = "java(r.getDecision().name())")
    @Mapping(target = "opinion", expression = "java(r.getOpinion())")
    ApprovalRecordVO toVO(ApprovalRecord r);
}

