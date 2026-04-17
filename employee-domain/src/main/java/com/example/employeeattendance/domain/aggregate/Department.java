package com.example.employeeattendance.domain.aggregate;

import com.example.employeeattendance.domain.valueobject.DepartmentId;
import com.example.employeeattendance.domain.valueobject.UserId;

import java.util.Objects;

/**
 * 部门聚合根（充血模型）。
 */
public class Department {
    private DepartmentId id;
    private String name;
    private String description;
    private UserId managerId;
    private Long version;

    private Department() {
    }

    public Department(DepartmentId id, String name) {
        this.id = id;
        setName(name);
        this.version = 0L;
    }

    public Department(DepartmentId id, String name, String description) {
        this.id = id;
        setName(name);
        setDescription(description);
        this.version = 0L;
    }

    public static Department of(DepartmentId id, String name) {
        return new Department(id, name);
    }

    public static Department of(DepartmentId id, String name, String description) {
        return new Department(id, name, description);
    }

    private void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Department name cannot be blank");
        }
        if (name.length() > 64) {
            throw new IllegalArgumentException("Department name too long");
        }
        this.name = name.trim();
    }

    private void setDescription(String description) {
        if (description != null && description.length() > 256) {
            throw new IllegalArgumentException("Department description too long");
        }
        this.description = description != null ? description.trim() : null;
    }

    public void rename(String newName) {
        setName(newName);
        this.version++;
    }

    public void updateDescription(String newDescription) {
        setDescription(newDescription);
        this.version++;
    }

    public void setManager(UserId managerId) {
        this.managerId = managerId;
        this.version++;
    }

    public DepartmentId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public UserId getManagerId() {
        return managerId;
    }

    public Long getVersion() {
        return version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Department that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

