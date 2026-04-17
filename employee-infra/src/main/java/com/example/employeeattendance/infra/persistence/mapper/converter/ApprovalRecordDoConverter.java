package com.example.employeeattendance.infra.persistence.mapper.converter;

import com.example.employeeattendance.domain.aggregate.ApprovalDecision;
import com.example.employeeattendance.domain.aggregate.ApprovalRecord;
import com.example.employeeattendance.infra.persistence.dto.ApprovalRecordDO;
import org.mapstruct.Mapper;
import org.springframework.context.annotation.Primary;

import java.time.LocalDateTime;

@Mapper(componentModel = "spring")
@Primary
public interface ApprovalRecordDoConverter {
    default ApprovalRecord toDomain(ApprovalRecordDO doObj) {
        if (doObj == null) return null;
        ApprovalDecision decision = ApprovalDecision.valueOf(doObj.getDecision());
        LocalDateTime createdAt = doObj.getCreatedAt();
        return new ApprovalRecord(
                doObj.getId(),
                doObj.getOvertimeApplicationId(),
                doObj.getManagerId(),
                decision,
                doObj.getOpinion(),
                createdAt
        );
    }

    default ApprovalRecordDO toDo(ApprovalRecord domain) {
        if (domain == null) return null;
        ApprovalRecordDO d = new ApprovalRecordDO();
        d.setId(domain.getId());
        d.setOvertimeApplicationId(domain.getOvertimeApplicationId());
        d.setManagerId(domain.getManagerId());
        d.setDecision(domain.getDecision().name());
        d.setOpinion(domain.getOpinion());
        d.setCreatedAt(domain.getCreatedAt());
        return d;
    }
}

