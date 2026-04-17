package com.example.employeeattendance.app.usecase.auth;

import com.example.employeeattendance.common.api.ResultCode;
import com.example.employeeattendance.common.constants.Roles;
import com.example.employeeattendance.common.exception.BusinessException;
import com.example.employeeattendance.common.security.CurrentUser;
import com.example.employeeattendance.domain.aggregate.User;
import com.example.employeeattendance.domain.entity.UserRole;
import com.example.employeeattendance.domain.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.Set;

@Service
public class AuthApplicationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthApplicationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public CurrentUser login(String username, String rawPassword) {
        String u = username == null ? null : username.trim();
        if (u == null || u.isEmpty()) {
            throw new BusinessException(ResultCode.USERNAME_OR_PASSWORD_WRONG);
        }

        User user = userRepository.findByUsername(u)
                .orElseThrow(() -> new BusinessException(ResultCode.USERNAME_OR_PASSWORD_WRONG));

        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new BusinessException(ResultCode.USERNAME_OR_PASSWORD_WRONG);
        }

        Set<Roles> roles = mapRoles(user.getRole());
        return new CurrentUser(
                user.getId().value(),
                user.getUsername(),
                user.getDepartmentId() == null ? null : user.getDepartmentId().value(),
                roles
        );
    }

    private Set<Roles> mapRoles(UserRole role) {
        if (role == null) {
            return EnumSet.noneOf(Roles.class);
        }
        return switch (role) {
            case ADMIN -> EnumSet.of(Roles.ADMIN);
            case DEPARTMENT_MANAGER -> EnumSet.of(Roles.DEPARTMENT_MANAGER);
            case EMPLOYEE -> EnumSet.of(Roles.EMPLOYEE);
        };
    }
}

