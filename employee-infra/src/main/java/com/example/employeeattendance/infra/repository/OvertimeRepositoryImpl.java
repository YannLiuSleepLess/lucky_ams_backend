package com.example.employeeattendance.infra.repository;

import com.example.employeeattendance.domain.aggregate.OvertimeApplication;
import com.example.employeeattendance.domain.repository.OvertimeRepository;
import com.example.employeeattendance.domain.valueobject.AttendanceDate;
import com.example.employeeattendance.domain.valueobject.DepartmentId;
import com.example.employeeattendance.domain.valueobject.UserId;
import com.example.employeeattendance.infra.persistence.dto.OvertimeApplicationDO;
import com.example.employeeattendance.infra.persistence.mapper.OvertimeMpMapper;
import com.example.employeeattendance.infra.persistence.mapper.converter.OvertimeApplicationDoConverter;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class OvertimeRepositoryImpl implements OvertimeRepository {
    private final OvertimeMpMapper overtimeMpMapper;
    private final OvertimeApplicationDoConverter converter;

    public OvertimeRepositoryImpl(OvertimeMpMapper overtimeMpMapper,
                                  OvertimeApplicationDoConverter converter) {
        this.overtimeMpMapper = overtimeMpMapper;
        this.converter = converter;
    }

    @Override
    public Optional<OvertimeApplication> findById(Long overtimeApplicationId) {
        OvertimeApplicationDO d = overtimeMpMapper.selectById(overtimeApplicationId);
        return Optional.ofNullable(converter.toDomain(d));
    }

    @Override
    public Optional<OvertimeApplication> findByUserIdAndWorkDate(UserId userId, AttendanceDate workDate) {
        OvertimeApplicationDO d = overtimeMpMapper.selectByUserIdAndWorkDate(userId.value(), workDate.value());
        return Optional.ofNullable(converter.toDomain(d));
    }

    @Override
    public void save(OvertimeApplication overtimeApplication) {
        OvertimeApplicationDO d = converter.toDo(overtimeApplication);
        d.setCreatedAt(LocalDateTime.now());
        d.setUpdatedAt(LocalDateTime.now());
        overtimeMpMapper.insert(d);
    }

    @Override
    public void update(OvertimeApplication overtimeApplication) {
        OvertimeApplicationDO d = converter.toDo(overtimeApplication);
        d.setUpdatedAt(LocalDateTime.now());
        overtimeMpMapper.updateById(d);
    }

    @Override
    public List<OvertimeApplication> listByUserIdAndMonth(UserId userId, String monthKey,
                                                          LocalDate startInclusive, LocalDate endExclusive) {
        return overtimeMpMapper.listByUserIdAndMonth(userId.value(), startInclusive, endExclusive)
                .stream().map(converter::toDomain).toList();
    }

    @Override
    public List<OvertimeApplication> listByDepartmentIdAndMonth(DepartmentId departmentId, String monthKey,
                                                                LocalDate startInclusive, LocalDate endExclusive) {
        return overtimeMpMapper.listByDepartmentIdAndMonth(departmentId.value(), startInclusive, endExclusive)
                .stream().map(converter::toDomain).toList();
    }

    @Override
    public List<OvertimeApplication> pageByDepartmentIdAndConditions(DepartmentId departmentId, String yearMonth,
                                                                     String state, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return overtimeMpMapper.pageByDepartmentIdAndConditions(departmentId.value(), yearMonth, state, offset, size)
                .stream().map(converter::toDomain).toList();
    }

    @Override
    public long countByDepartmentIdAndConditions(DepartmentId departmentId, String yearMonth, String state) {
        return overtimeMpMapper.countByDepartmentIdAndConditions(departmentId.value(), yearMonth, state);
    }

    @Override
    public List<OvertimeApplication> pageByConditions(String username, DepartmentId departmentId, String state,
                                                      LocalDate startDate, LocalDate endDate, Integer page, Integer size) {
        int offset = (page - 1) * size;
        Long deptId = departmentId != null ? departmentId.value() : null;
        return overtimeMpMapper.pageByConditions(username, deptId, state, startDate, endDate, offset, size)
                .stream().map(converter::toDomain).toList();
    }

    @Override
    public long countByConditions(String username, DepartmentId departmentId, String state,
                                  LocalDate startDate, LocalDate endDate) {
        Long deptId = departmentId != null ? departmentId.value() : null;
        return overtimeMpMapper.countByConditions(username, deptId, state, startDate, endDate);
    }
}

