package com.example.employeeattendance.common.constants;

/**
 * RBAC 角色枚举。
 * <p>注意：Spring Security 的权限通常以 "ROLE_" 前缀为准。</p>
 */
public enum Roles {
    ADMIN("ROLE_ADMIN"),
    DEPARTMENT_MANAGER("ROLE_DEPARTMENT_MANAGER"),
    EMPLOYEE("ROLE_EMPLOYEE");

    private final String authority;

    Roles(String authority) {
        this.authority = authority;
    }

    public String authority() {
        return authority;
    }
}

