package com.example.employeeattendance.domain.aggregate;

import com.example.employeeattendance.domain.entity.UserRole;
import com.example.employeeattendance.domain.valueobject.DepartmentId;
import com.example.employeeattendance.domain.valueobject.UserId;

import java.util.Objects;

/**
 * 用户聚合根。
 */
public class User {
    private UserId id;
    private String username;
    private String passwordHash;
    private UserRole role;
    private DepartmentId departmentId; // 管理员可为空
    private Long version;

    private User() {
    }

    public User(UserId id, String username, String passwordHash, UserRole role, DepartmentId departmentId) {
        this.id = Objects.requireNonNull(id, "id");
        setUsername(username);
        setPasswordHash(passwordHash);
        this.role = Objects.requireNonNull(role, "role");
        this.departmentId = departmentId;
        this.version = 0L;
    }

    public static User of(UserId id, String username, String passwordHash, UserRole role, DepartmentId departmentId) {
        return new User(id, username, passwordHash, role, departmentId);
    }

    private void setUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("username cannot be blank");
        }
        String u = username.trim();
        if (u.length() < 3 || u.length() > 32) {
            throw new IllegalArgumentException("username length invalid");
        }
        this.username = u;
    }

    private void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("passwordHash cannot be blank");
        }
        if (passwordHash.length() > 200) {
            throw new IllegalArgumentException("passwordHash too long");
        }
        this.passwordHash = passwordHash;
    }

    public void changePassword(String newPasswordHash) {
        setPasswordHash(newPasswordHash);
        this.version++;
    }

    public void assignDepartment(DepartmentId departmentId) {
        this.departmentId = departmentId;
        this.version++;
    }

    public UserId getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public UserRole getRole() {
        return role;
    }

    public DepartmentId getDepartmentId() {
        return departmentId;
    }

    public Long getVersion() {
        return version;
    }
}

