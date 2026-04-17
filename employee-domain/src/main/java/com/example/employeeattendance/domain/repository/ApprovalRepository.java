package com.example.employeeattendance.domain.repository;

import com.example.employeeattendance.domain.aggregate.ApprovalRecord;

import java.util.List;
import java.util.Optional;

public interface ApprovalRepository {
    Optional<ApprovalRecord> findById(Long approvalRecordId);

    void save(ApprovalRecord record);

    List<ApprovalRecord> listByOvertimeId(Long overtimeApplicationId);
}

