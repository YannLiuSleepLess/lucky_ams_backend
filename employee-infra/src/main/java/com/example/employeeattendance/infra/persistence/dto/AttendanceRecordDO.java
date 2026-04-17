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
@TableName("attendance_record")
public class AttendanceRecordDO {
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("work_date")
    private LocalDate workDate;

    @TableField("check_in_time")
    private LocalTime checkInTime;

    @TableField("check_out_time")
    private LocalTime checkOutTime;

    @TableField("late_minutes")
    private Integer lateMinutes;

    @TableField("early_leave_minutes")
    private Integer earlyLeaveMinutes;

    private Long version;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}

