package com.example.employeeattendance.api.converter;

import com.example.employeeattendance.app.usecase.attendance.dto.AttendanceDetailDTO;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalTime;

@Component
public class AttendanceConverterHelper {
    
    @Named("calculateWorkHours")
    public String calculateWorkHours(AttendanceDetailDTO dto) {
        return calculateWorkHours(dto.getCheckInTime(), dto.getCheckOutTime());
    }
    
    @Named("calculateStatus")
    public String calculateStatus(AttendanceDetailDTO dto) {
        return calculateStatus(dto.getLateMinutes(), dto.getEarlyLeaveMinutes(),
                              dto.getCheckInTime(), dto.getCheckOutTime());
    }
    
    public String calculateWorkHours(LocalTime checkInTime, LocalTime checkOutTime) {
        if (checkInTime == null || checkOutTime == null) {
            return "-";
        }
        
        Duration duration = Duration.between(checkInTime, checkOutTime);
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        return hours + "小时" + minutes + "分钟";
    }
    
    public String calculateStatus(Integer lateMinutes, Integer earlyLeaveMinutes,
                                  LocalTime checkInTime, LocalTime checkOutTime) {
        if (checkInTime == null && checkOutTime == null) {
            return "未打卡";
        } else if (checkInTime == null) {
            return "未上班打卡";
        } else if (checkOutTime == null) {
            return "未下班打卡";
        } else if (lateMinutes > 0 && earlyLeaveMinutes > 0) {
            return "迟到早退";
        } else if (lateMinutes > 0) {
            return "迟到";
        } else if (earlyLeaveMinutes > 0) {
            return "早退";
        } else {
            return "正常";
        }
    }
}
