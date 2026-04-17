package com.example.employeeattendance.domain.repository;

import com.example.employeeattendance.domain.aggregate.User;
import com.example.employeeattendance.domain.entity.UserRole;
import com.example.employeeattendance.domain.valueobject.DepartmentId;
import com.example.employeeattendance.domain.valueobject.UserId;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByUsername(String username);

    Optional<User> findById(UserId id);

    void save(User user);

    void update(User user);

    List<User> listByDepartmentId(DepartmentId departmentId);

    /**
     * 分页查询用户列表
     *
     * @param page 页码，从1开始
     * @param size 每页大小
     * @return 用户列表
     */
    List<User> pageUsers(int page, int size);

    /**
     * 获取用户总数
     *
     * @return 用户总数
     */
    long countUsers();

    /**
     * 根据用户ID列表查询用户
     *
     * @param ids 用户ID列表
     * @return 用户列表
     */
    List<User> findByIds(List<UserId> ids);

    /**
     * 根据条件分页查询用户列表
     *
     * @param username 用户名（模糊查询）
     * @param departmentId 部门ID
     * @param role 角色
     * @param page 页码，从1开始
     * @param size 每页大小
     * @return 用户列表
     */
    List<User> pageUsersByConditions(String username, DepartmentId departmentId, UserRole role, int page, int size);

    /**
     * 根据条件获取用户总数
     *
     * @param username 用户名（模糊查询）
     * @param departmentId 部门ID
     * @param role 角色
     * @return 用户总数
     */
    long countUsersByConditions(String username, DepartmentId departmentId, UserRole role);
}
