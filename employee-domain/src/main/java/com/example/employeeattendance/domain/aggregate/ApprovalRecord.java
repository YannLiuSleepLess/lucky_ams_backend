package com.example.employeeattendance.domain.aggregate;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 审批留痕记录。
 */
public class ApprovalRecord {
    private Long id;
    private Long overtimeApplicationId;
    private Long managerId;
    private ApprovalDecision decision;
    private String opinion;
    private LocalDateTime createdAt;

    private ApprovalRecord() {
    }

    public ApprovalRecord(Long id,
                          Long overtimeApplicationId,
                          Long managerId,
                          ApprovalDecision decision,
                          String opinion,
                          LocalDateTime createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.overtimeApplicationId = Objects.requireNonNull(overtimeApplicationId, "overtimeApplicationId");
        this.managerId = Objects.requireNonNull(managerId, "managerId");
        this.decision = Objects.requireNonNull(decision, "decision");
        this.opinion = normalizeOpinion(opinion);
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }

    private String normalizeOpinion(String opinion) {
        if (opinion == null) {
            return null;
        }
        String v = opinion.trim();
        if (v.isBlank()) {
            return null;
        }
        if (v.length() > 500) {
            throw new IllegalArgumentException("opinion too long");
        }
        return v;
    }

    public static ApprovalRecord of(Long id,
                                    Long overtimeApplicationId,
                                    Long managerId,
                                    ApprovalDecision decision,
                                    String opinion) {
        return new ApprovalRecord(id, overtimeApplicationId, managerId, decision, opinion, LocalDateTime.now());
    }

    public Long getId() {
        return id;
    }

    public Long getOvertimeApplicationId() {
        return overtimeApplicationId;
    }

    public Long getManagerId() {
        return managerId;
    }

    public ApprovalDecision getDecision() {
        return decision;
    }

    public String getOpinion() {
        return opinion;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

