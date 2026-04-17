package com.example.employeeattendance.domain.repository;

import com.example.employeeattendance.domain.aggregate.Department;
import com.example.employeeattendance.domain.valueobject.DepartmentId;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository {
    Optional<Department> findById(DepartmentId id);

    void save(Department department);

    List<Department> listAll();

    List<Department> listByIds(List<DepartmentId> ids);
}

