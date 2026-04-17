package com.example.employeeattendance.start;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication(scanBasePackages = "com.example.employeeattendance")
@ConfigurationPropertiesScan
@MapperScan("com.example.employeeattendance.infra.persistence.mapper")
public class EmployeeAttendanceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeAttendanceApplication.class, args);
    }
}
