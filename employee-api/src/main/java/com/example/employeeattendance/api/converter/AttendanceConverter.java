package com.example.employeeattendance.api.converter;

import com.example.employeeattendance.app.usecase.attendance.dto.AttendanceDetailDTO;
import com.example.employeeattendance.app.usecase.attendance.dto.MonthlyAttendanceStatsDTO;
import com.example.employeeattendance.api.vo.AttendanceDetailVO;
import com.example.employeeattendance.api.vo.AttendanceMonthlyStatsVO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", uses = {AttendanceConverterHelper.class})
public interface AttendanceConverter {
    
    @Mapping(target = "username", constant = "")
    @Mapping(target = "departmentName", constant = "")
    @Mapping(target = "workHours", source = "dto", qualifiedByName = "calculateWorkHours")
    @Mapping(target = "status", source = "dto", qualifiedByName = "calculateStatus")
    AttendanceDetailVO toVO(AttendanceDetailDTO dto);
    
    List<AttendanceDetailVO> toVOList(List<AttendanceDetailDTO> dtoList);
    
    AttendanceMonthlyStatsVO toVO(MonthlyAttendanceStatsDTO dto);
}
