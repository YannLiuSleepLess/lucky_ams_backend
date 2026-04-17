package com.example.employeeattendance.app.usecase.user;

import com.example.employeeattendance.common.api.ResultCode;
import com.example.employeeattendance.common.constants.Roles;
import com.example.employeeattendance.common.exception.BusinessException;
import com.example.employeeattendance.common.security.CurrentUser;
import com.example.employeeattendance.common.security.CurrentUserProvider;
import com.example.employeeattendance.common.util.IdGenerator;
import com.example.employeeattendance.domain.aggregate.User;
import com.example.employeeattendance.domain.entity.UserRole;
import com.example.employeeattendance.domain.repository.DepartmentRepository;
import com.example.employeeattendance.domain.repository.UserRepository;
import com.example.employeeattendance.domain.valueobject.DepartmentId;
import com.example.employeeattendance.domain.valueobject.UserId;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserApplicationService {
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final CurrentUserProvider currentUserProvider;
    private final PasswordEncoder passwordEncoder;

    public UserApplicationService(UserRepository userRepository,
                                  DepartmentRepository departmentRepository,
                                  CurrentUserProvider currentUserProvider,
                                  PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.currentUserProvider = currentUserProvider;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<User> pageUsers(int page, int size) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 权限：只有管理员可以查看所有用户
        if (!currentUser.roles().contains(Roles.ADMIN)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        return userRepository.pageUsers(page, size);
    }

    @Transactional(readOnly = true)
    public long countUsers() {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 权限：只有管理员可以查看用户总数
        if (!currentUser.roles().contains(Roles.ADMIN)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        return userRepository.countUsers();
    }

    @Transactional(readOnly = true)
    public List<User> pageUsersByConditions(String username, Long departmentId, String role, int page, int size) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 权限：只有管理员可以查看所有用户
        if (!currentUser.roles().contains(Roles.ADMIN)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 处理参数
        DepartmentId deptId = departmentId != null ? DepartmentId.of(departmentId) : null;
        UserRole userRole = null;
        if (role != null && !role.isEmpty()) {
            try {
                userRole = UserRole.valueOf(role);
            } catch (IllegalArgumentException e) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "Invalid role");
            }
        }

        return userRepository.pageUsersByConditions(username, deptId, userRole, page, size);
    }

    @Transactional(readOnly = true)
    public long countUsersByConditions(String username, Long departmentId, String role) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 权限：只有管理员可以查看用户总数
        if (!currentUser.roles().contains(Roles.ADMIN)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 处理参数
        DepartmentId deptId = departmentId != null ? DepartmentId.of(departmentId) : null;
        UserRole userRole = null;
        if (role != null && !role.isEmpty()) {
            try {
                userRole = UserRole.valueOf(role);
            } catch (IllegalArgumentException e) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "Invalid role");
            }
        }

        return userRepository.countUsersByConditions(username, deptId, userRole);
    }

    @Transactional
    public Long createUser(String username, String password, Long departmentId, String role) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 权限：只有管理员可以创建用户
        if (!currentUser.roles().contains(Roles.ADMIN)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 检查角色是否有效
        UserRole userRole;
        try {
            userRole = UserRole.valueOf(role);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "Invalid role");
        }

        // 检查部门是否存在
        DepartmentId deptId = departmentId != null ? DepartmentId.of(departmentId) : null;
        if (deptId != null) {
            var department = departmentRepository.findById(deptId);
            if (department.isEmpty()) {
                throw new BusinessException(ResultCode.DEPARTMENT_NOT_FOUND);
            }

            // 检查部门是否已有DEPARTMENT_MANAGER
            if (userRole == UserRole.DEPARTMENT_MANAGER) {
                var existingUsers = userRepository.listByDepartmentId(deptId);
                for (var user : existingUsers) {
                    if (user.getRole() == UserRole.DEPARTMENT_MANAGER) {
                        throw new BusinessException(ResultCode.BAD_REQUEST, "Department already has a manager");
                    }
                }
            }
        }

        // 检查用户名是否已存在
        var existingUser = userRepository.findByUsername(username);
        if (existingUser.isPresent()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "Username already exists");
        }

        // 创建用户
        long id = IdGenerator.nextId();
        String passwordHash = passwordEncoder.encode(password);
        User user = User.of(UserId.of(id), username, passwordHash, userRole, deptId);
        userRepository.save(user);

        // 如果是部门经理，设置为部门负责人
        if (deptId != null && userRole == UserRole.DEPARTMENT_MANAGER) {
            var department = departmentRepository.findById(deptId).get();
            department.setManager(UserId.of(id));
            departmentRepository.save(department);
        }

        return id;
    }

    @Transactional(readOnly = true)
    public String getUsernameById(Long userId) {
        var user = userRepository.findById(UserId.of(userId));
        return user.map(User::getUsername).orElse(null);
    }

    @Transactional(readOnly = true)
    public Long getUserDepartmentId(Long userId) {
        var user = userRepository.findById(UserId.of(userId));
        return user.map(u -> u.getDepartmentId() != null ? u.getDepartmentId().value() : null).orElse(null);
    }

    @Transactional(readOnly = true)
    public Map<Long, String> getUsernamesByIds(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<UserId> ids = userIds.stream().map(UserId::of).collect(Collectors.toList());
        List<User> users = userRepository.findByIds(ids);
        Map<Long, String> usernameMap = new HashMap<>();
        for (User user : users) {
            usernameMap.put(user.getId().value(), user.getUsername());
        }
        return usernameMap;
    }

    @Transactional(readOnly = true)
    public Map<Long, Long> getUserDepartmentIds(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<UserId> ids = userIds.stream().map(UserId::of).collect(Collectors.toList());
        List<User> users = userRepository.findByIds(ids);
        Map<Long, Long> departmentIdMap = new HashMap<>();
        for (User user : users) {
            if (user.getDepartmentId() != null) {
                departmentIdMap.put(user.getId().value(), user.getDepartmentId().value());
            }
        }
        return departmentIdMap;
    }
}
