package com.example.employeeattendance.common.security;

/**
 * 应用层通过该接口获取当前用户信息，避免领域/应用层直接依赖 Spring Security。
 */
public interface CurrentUserProvider {
    CurrentUser getCurrentUser();
}

