package com.example.employeeattendance.infra.persistence.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("approval_record")
public class ApprovalRecordDO {
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    @TableField("overtime_application_id")
    private Long overtimeApplicationId;

    @TableField("manager_id")
    private Long managerId;

    private String decision;

    private String opinion;

    @TableField("created_at")
    private LocalDateTime createdAt;
}

