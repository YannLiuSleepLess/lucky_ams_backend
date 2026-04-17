package com.example.employeeattendance.infra.repository;

import com.example.employeeattendance.domain.aggregate.AttendanceRecord;
import com.example.employeeattendance.domain.repository.AttendanceRepository;
import com.example.employeeattendance.domain.valueobject.AttendanceDate;
import com.example.employeeattendance.domain.valueobject.MonthlyAttendanceStats;
import com.example.employeeattendance.domain.valueobject.UserId;
import com.example.employeeattendance.infra.persistence.dto.AttendanceRecordDO;
import com.example.employeeattendance.infra.persistence.dto.MonthlyAttendanceStatsAgg;
import com.example.employeeattendance.infra.persistence.mapper.AttendanceMpMapper;
import com.example.employeeattendance.infra.persistence.mapper.converter.AttendanceRecordDoConverter;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class AttendanceRepositoryImpl implements AttendanceRepository {
    private final AttendanceMpMapper attendanceMpMapper;
    private final AttendanceRecordDoConverter converter;

    public AttendanceRepositoryImpl(AttendanceMpMapper attendanceMpMapper,
                                    AttendanceRecordDoConverter converter) {
        this.attendanceMpMapper = attendanceMpMapper;
        this.converter = converter;
    }

    @Override
    public Optional<AttendanceRecord> findByUserIdAndDate(UserId userId, AttendanceDate date) {
        AttendanceRecordDO d = attendanceMpMapper.selectByUserIdAndDate(userId.value(), date.value());
        return Optional.ofNullable(converter.toDomain(d));
    }

    @Override
    public void save(AttendanceRecord record) {
        AttendanceRecordDO d = converter.toDo(record);
        d.setCreatedAt(LocalDateTime.now());
        d.setUpdatedAt(LocalDateTime.now());
        attendanceMpMapper.insert(d);
    }

    @Override
    public void update(AttendanceRecord record) {
        AttendanceRecordDO d = converter.toDo(record);
        d.setUpdatedAt(LocalDateTime.now());
        attendanceMpMapper.updateById(d);
    }

    @Override
    public MonthlyAttendanceStats monthlyStatsForUser(UserId userId, String monthKey, LocalDate startInclusive, LocalDate endExclusive) {
        MonthlyAttendanceStatsAgg agg = attendanceMpMapper.monthlyStatsForUser(userId.value(), startInclusive, endExclusive);
        return new MonthlyAttendanceStats(
                monthKey,
                agg.getWorkDays(),
                agg.getLateDays(),
                agg.getEarlyLeaveDays(),
                agg.getTotalLateMinutes(),
                agg.getTotalEarlyLeaveMinutes()
        );
    }

    @Override
    public List<AttendanceRecord> listByUserIdAndWorkDateBetween(UserId userId, LocalDate startInclusive, LocalDate endExclusive, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return attendanceMpMapper.listByUserIdAndWorkDateBetween(userId.value(), startInclusive, endExclusive, offset, size).stream()
                .map(converter::toDomain)
                .toList();
    }

    @Override
    public List<AttendanceRecord> pageAttendanceRecords(String username, Long departmentId, LocalDate startDate, LocalDate endDate, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return attendanceMpMapper.pageAttendanceRecords(username, departmentId, startDate, endDate, offset, size).stream()
                .map(converter::toDomain)
                .toList();
    }

    @Override
    public long countAttendanceRecords(String username, Long departmentId, LocalDate startDate, LocalDate endDate) {
        return attendanceMpMapper.countAttendanceRecords(username, departmentId, startDate, endDate);
    }
}

