package com.example.employeeattendance.api.vo;

import java.time.LocalDateTime;

public record ApprovalRecordVO(
        Long id,
        Long overtimeApplicationId,
        Long managerId,
        String decision,
        String opinion,
        LocalDateTime createdAt
) {
}

