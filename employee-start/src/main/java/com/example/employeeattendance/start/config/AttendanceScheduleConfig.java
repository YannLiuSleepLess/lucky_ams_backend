package com.example.employeeattendance.start.config;

import com.example.employeeattendance.domain.valueobject.WorkSchedule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.time.LocalTime;

@Configuration
public class AttendanceScheduleConfig {
    @Value("${employee.attendance.standard-start}")
    private String standardStart;

    @Value("${employee.attendance.standard-end}")
    private String standardEnd;

    @Bean
    public WorkSchedule workSchedule() {
        LocalTime start = LocalTime.parse(standardStart);
        LocalTime end = LocalTime.parse(standardEnd);
        // 宽容分钟数在演示版默认为 0；如需可继续扩展成属性
        return WorkSchedule.of(start, end, Duration.ZERO);
    }
}

