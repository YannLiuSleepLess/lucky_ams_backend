package com.example.employeeattendance.infra.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.employeeattendance.domain.aggregate.User;
import com.example.employeeattendance.domain.entity.UserRole;
import com.example.employeeattendance.domain.repository.UserRepository;
import com.example.employeeattendance.domain.valueobject.DepartmentId;
import com.example.employeeattendance.domain.valueobject.UserId;
import com.example.employeeattendance.infra.persistence.dto.UserDO;
import com.example.employeeattendance.infra.persistence.mapper.UserMpMapper;
import com.example.employeeattendance.infra.persistence.mapper.converter.UserDoConverter;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class UserRepositoryImpl implements UserRepository {
    private final UserMpMapper userMpMapper;
    private final UserDoConverter userDoConverter;

    public UserRepositoryImpl(UserMpMapper userMpMapper, UserDoConverter userDoConverter) {
        this.userMpMapper = userMpMapper;
        this.userDoConverter = userDoConverter;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        UserDO d = userMpMapper.selectByUsername(username);
        return Optional.ofNullable(userDoConverter.toDomain(d));
    }

    @Override
    public Optional<User> findById(UserId id) {
        UserDO d = userMpMapper.selectById(id.value());
        return Optional.ofNullable(userDoConverter.toDomain(d));
    }

    @Override
    public void save(User user) {
        UserDO d = userDoConverter.toDo(user);
        d.setVersion(user.getVersion());
        LocalDateTime now = LocalDateTime.now();
        d.setCreatedAt(now);
        d.setUpdatedAt(now);
        userMpMapper.insert(d);
    }

    @Override
    public void update(User user) {
        UserDO d = userDoConverter.toDo(user);
        d.setUpdatedAt(LocalDateTime.now());
        d.setVersion(user.getVersion());
        userMpMapper.updateById(d);
    }

    @Override
    public List<User> listByDepartmentId(DepartmentId departmentId) {
        QueryWrapper<UserDO> wrapper = new QueryWrapper<>();
        wrapper.eq("department_id", departmentId.value());
        List<UserDO> dos = userMpMapper.selectList(wrapper);
        return dos.stream().map(userDoConverter::toDomain).toList();
    }

    @Override
    public List<User> pageUsers(int page, int size) {
        int offset = (page - 1) * size;
        List<UserDO> dos = userMpMapper.selectPageUsers(offset, size);
        return dos.stream().map(userDoConverter::toDomain).toList();
    }

    @Override
    public long countUsers() {
        return userMpMapper.countUsers();
    }

    @Override
    public List<User> findByIds(List<UserId> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> idValues = ids.stream().map(UserId::value).collect(Collectors.toList());
        return userMpMapper.selectByIds(idValues).stream()
                .map(userDoConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> pageUsersByConditions(String username, DepartmentId departmentId, UserRole role, int page, int size) {
        int offset = (page - 1) * size;
        String roleStr = role != null ? role.name() : null;
        Long deptId = departmentId != null ? departmentId.value() : null;
        List<UserDO> dos = userMpMapper.selectPageUsersByConditions(username, deptId, roleStr, offset, size);
        return dos.stream().map(userDoConverter::toDomain).toList();
    }

    @Override
    public long countUsersByConditions(String username, DepartmentId departmentId, UserRole role) {
        String roleStr = role != null ? role.name() : null;
        Long deptId = departmentId != null ? departmentId.value() : null;
        return userMpMapper.countUsersByConditions(username, deptId, roleStr);
    }
}
