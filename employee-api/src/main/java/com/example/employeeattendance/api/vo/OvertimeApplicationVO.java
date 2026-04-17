package com.example.employeeattendance.api.vo;

import java.time.LocalDate;
import java.time.LocalTime;

public record OvertimeApplicationVO(
        Long id,
        Long userId,
        String username,
        Long departmentId,
        String departmentName,
        LocalDate workDate,
        LocalTime startTime,
        LocalTime endTime,
        Long requestedMinutes,
        Long approvedMinutes,
        String state,
        String reason,
        String lastManagerOpinion
) {
}

