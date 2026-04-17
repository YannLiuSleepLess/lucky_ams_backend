package com.example.employeeattendance.infra.persistence.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("employee_user")
public class UserDO {
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    private String username;

    @TableField("password_hash")
    private String passwordHash;

    /**
     * ADMIN / DEPARTMENT_MANAGER / EMPLOYEE
     */
    private String role;

    @TableField("department_id")
    private Long departmentId;

    private Long version;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}

