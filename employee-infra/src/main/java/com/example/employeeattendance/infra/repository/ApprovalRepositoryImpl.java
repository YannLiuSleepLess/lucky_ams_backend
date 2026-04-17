package com.example.employeeattendance.infra.repository;

import com.example.employeeattendance.domain.aggregate.ApprovalRecord;
import com.example.employeeattendance.domain.repository.ApprovalRepository;
import com.example.employeeattendance.infra.persistence.dto.ApprovalRecordDO;
import com.example.employeeattendance.infra.persistence.mapper.ApprovalMpMapper;
import com.example.employeeattendance.infra.persistence.mapper.converter.ApprovalRecordDoConverter;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ApprovalRepositoryImpl implements ApprovalRepository {
    private final ApprovalMpMapper approvalMpMapper;
    private final ApprovalRecordDoConverter converter;

    public ApprovalRepositoryImpl(ApprovalMpMapper approvalMpMapper,
                                  ApprovalRecordDoConverter converter) {
        this.approvalMpMapper = approvalMpMapper;
        this.converter = converter;
    }

    @Override
    public Optional<ApprovalRecord> findById(Long approvalRecordId) {
        ApprovalRecordDO d = approvalMpMapper.selectById(approvalRecordId);
        return Optional.ofNullable(converter.toDomain(d));
    }

    @Override
    public void save(ApprovalRecord record) {
        ApprovalRecordDO d = converter.toDo(record);
        approvalMpMapper.insert(d);
    }

    @Override
    public List<ApprovalRecord> listByOvertimeId(Long overtimeApplicationId) {
        return approvalMpMapper.listByOvertimeId(overtimeApplicationId).stream()
                .map(converter::toDomain)
                .toList();
    }
}

