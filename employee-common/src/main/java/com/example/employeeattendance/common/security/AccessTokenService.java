package com.example.employeeattendance.common.security;

import java.time.Duration;

/**
 * JWT Token 服务接口，便于 Controller 使用、Security Filter 复用。
 */
public interface AccessTokenService {
    String createToken(CurrentUser user);

    JwtClaims parseAndValidate(String token);

    void logout(String token, Duration ttl);
}

