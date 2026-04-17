package com.example.employeeattendance.start.bootstrap;

import com.example.employeeattendance.common.util.IdGenerator;
import com.example.employeeattendance.domain.aggregate.Department;
import com.example.employeeattendance.domain.aggregate.User;
import com.example.employeeattendance.domain.entity.UserRole;
import com.example.employeeattendance.domain.repository.DepartmentRepository;
import com.example.employeeattendance.domain.repository.UserRepository;
import com.example.employeeattendance.domain.valueobject.DepartmentId;
import com.example.employeeattendance.domain.valueobject.UserId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class DataInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(DepartmentRepository departmentRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        try {
            initIfEmpty();
        } catch (Exception e) {
            // 如果数据库未就绪，不阻断应用启动
            log.warn("DataInitializer skipped: {}", e.getMessage());
        }
    }

    private void initIfEmpty() {
        Optional<User> admin = userRepository.findByUsername("admin");
        if (admin.isPresent()) {
            return;
        }

        long deptId = IdGenerator.nextId();
        Department dept = Department.of(DepartmentId.of(deptId), "Default Department");
        departmentRepository.save(dept);

        String adminHash = passwordEncoder.encode("admin123");
        User adminUser = User.of(
                UserId.of(IdGenerator.nextId()),
                "admin",
                adminHash,
                UserRole.ADMIN,
                null
        );
        userRepository.save(adminUser);

        String mgrHash = passwordEncoder.encode("manager123");
        User mgrUser = User.of(
                UserId.of(IdGenerator.nextId()),
                "manager",
                mgrHash,
                UserRole.DEPARTMENT_MANAGER,
                DepartmentId.of(deptId)
        );
        userRepository.save(mgrUser);

        String empHash = passwordEncoder.encode("employee123");
        User empUser = User.of(
                UserId.of(IdGenerator.nextId()),
                "employee",
                empHash,
                UserRole.EMPLOYEE,
                DepartmentId.of(deptId)
        );
        userRepository.save(empUser);
    }
}

