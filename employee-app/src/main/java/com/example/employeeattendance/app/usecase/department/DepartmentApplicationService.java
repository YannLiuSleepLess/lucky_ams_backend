package com.example.employeeattendance.app.usecase.department;

import com.example.employeeattendance.common.api.ResultCode;
import com.example.employeeattendance.common.constants.Roles;
import com.example.employeeattendance.common.exception.BusinessException;
import com.example.employeeattendance.common.security.CurrentUser;
import com.example.employeeattendance.common.security.CurrentUserProvider;
import com.example.employeeattendance.common.util.IdGenerator;
import com.example.employeeattendance.domain.aggregate.Department;
import com.example.employeeattendance.domain.aggregate.User;
import com.example.employeeattendance.domain.repository.DepartmentRepository;
import com.example.employeeattendance.domain.repository.UserRepository;
import com.example.employeeattendance.domain.valueobject.DepartmentId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DepartmentApplicationService {
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;

    public DepartmentApplicationService(DepartmentRepository departmentRepository,
                                        UserRepository userRepository,
                                        CurrentUserProvider currentUserProvider) {
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public Long createDepartment(String name, String description) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        ensureAdmin(currentUser);

        long id = IdGenerator.nextId();
        Department dept = Department.of(DepartmentId.of(id), name, description);
        departmentRepository.save(dept);
        return id;
    }

    @Transactional
    public Department renameDepartment(Long departmentId, String newName) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        ensureAdmin(currentUser);

        Department dept = departmentRepository.findById(DepartmentId.of(departmentId))
                .orElseThrow(() -> new BusinessException(ResultCode.DEPARTMENT_NOT_FOUND));
        dept.rename(newName);
        departmentRepository.save(dept);
        return dept;
    }

    /**
     * 仅管理员为员工指定部门归属。
     */
    @Transactional
    public void assignEmployeeToDepartment(Long employeeId, Long departmentId) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        ensureAdmin(currentUser);

        var employee = userRepository.findById(com.example.employeeattendance.domain.valueobject.UserId.of(employeeId))
                .orElseThrow(() -> new BusinessException(ResultCode.USER_NOT_FOUND));
        // 员工角色归属不在此处变更，只更新部门归属
        employee.assignDepartment(DepartmentId.of(departmentId));
        userRepository.update(employee);
    }

    @Transactional(readOnly = true)
    public List<Department> listDepartments() {
        return departmentRepository.listAll();
    }

    @Transactional(readOnly = true)
    public List<User> listUsersByDepartment(Long departmentId) {
        return userRepository.listByDepartmentId(DepartmentId.of(departmentId));
    }

    @Transactional(readOnly = true)
    public String getUsernameById(Long userId) {
        var user = userRepository.findById(com.example.employeeattendance.domain.valueobject.UserId.of(userId));
        return user.map(User::getUsername).orElse(null);
    }

    private void ensureAdmin(CurrentUser currentUser) {
        if (currentUser == null || currentUser.roles() == null || !currentUser.roles().contains(Roles.ADMIN)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
    }

    @Transactional(readOnly = true)
    public Map<Long, String> getDepartmentNamesByIds(List<Long> departmentIds) {
        List<Department> departments = departmentRepository.listByIds(
                departmentIds.stream().map(DepartmentId::of).collect(java.util.stream.Collectors.toList())
        );
        Map<Long, String> departmentNameMap = new HashMap<>();
        for (Department dept : departments) {
            departmentNameMap.put(dept.getId().value(), dept.getName());
        }
        return departmentNameMap;
    }

    @Transactional(readOnly = true)
    public Map<Long, String> getDepartmentNameMap() {
        List<Department> departments = departmentRepository.listAll();
        Map<Long, String> departmentMap = new HashMap<>();
        for (Department dept : departments) {
            departmentMap.put(dept.getId().value(), dept.getName());
        }
        return departmentMap;
    }
}
