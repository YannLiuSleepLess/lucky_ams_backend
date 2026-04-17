package com.example.employeeattendance.infra.persistence.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("overtime_application")
public class OvertimeApplicationDO {
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("department_id")
    private Long departmentId;

    @TableField("work_date")
    private LocalDate workDate;

    @TableField("start_time")
    private LocalTime startTime;

    @TableField("end_time")
    private LocalTime endTime;

    @TableField("requested_minutes")
    private Long requestedMinutes;

    @TableField("approved_minutes")
    private Long approvedMinutes;

    private String state;

    private String reason;

    @TableField("last_manager_id")
    private Long lastManagerId;

    @TableField("last_manager_opinion")
    private String lastManagerOpinion;

    private Long version;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}

