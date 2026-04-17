package com.example.employeeattendance.infra.repository;

import com.example.employeeattendance.domain.aggregate.Department;
import com.example.employeeattendance.domain.repository.DepartmentRepository;
import com.example.employeeattendance.domain.valueobject.DepartmentId;
import com.example.employeeattendance.infra.persistence.dto.DepartmentDO;
import com.example.employeeattendance.infra.persistence.mapper.DepartmentMpMapper;
import com.example.employeeattendance.infra.persistence.mapper.converter.DepartmentDoConverter;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class DepartmentRepositoryImpl implements DepartmentRepository {
    private final DepartmentMpMapper departmentMpMapper;
    private final DepartmentDoConverter departmentDoConverter;

    public DepartmentRepositoryImpl(DepartmentMpMapper departmentMpMapper,
                                    DepartmentDoConverter departmentDoConverter) {
        this.departmentMpMapper = departmentMpMapper;
        this.departmentDoConverter = departmentDoConverter;
    }

    @Override
    public Optional<Department> findById(DepartmentId id) {
        DepartmentDO d = departmentMpMapper.selectById(id.value());
        return Optional.ofNullable(departmentDoConverter.toDomain(d));
    }

    @Override
    public void save(Department department) {
        DepartmentDO d = departmentDoConverter.toDo(department);
        LocalDateTime now = LocalDateTime.now();
        d.setCreatedAt(now);
        d.setUpdatedAt(now);
        departmentMpMapper.updateById(d);
    }

    @Override
    public List<Department> listAll() {
        return departmentMpMapper.selectAll().stream().map(departmentDoConverter::toDomain).toList();
    }

    @Override
    public List<Department> listByIds(List<DepartmentId> ids) {
        if (ids == null || ids.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        List<Long> idValues = ids.stream().map(DepartmentId::value).collect(java.util.stream.Collectors.toList());
        return departmentMpMapper.selectBatchIds(idValues).stream().map(departmentDoConverter::toDomain).toList();
    }
}

