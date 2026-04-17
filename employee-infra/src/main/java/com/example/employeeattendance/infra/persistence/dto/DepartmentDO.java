package com.example.employeeattendance.infra.persistence.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("employee_department")
public class DepartmentDO {
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    private String name;

    private String description;

    @TableField("manager_id")
    private Long managerId;

    private Long version;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}

