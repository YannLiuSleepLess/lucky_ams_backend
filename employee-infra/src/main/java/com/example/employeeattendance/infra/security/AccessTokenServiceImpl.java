package com.example.employeeattendance.infra.security;

import com.example.employeeattendance.common.constants.Roles;
import com.example.employeeattendance.common.security.AccessTokenService;
import com.example.employeeattendance.common.security.CurrentUser;
import com.example.employeeattendance.common.security.JwtClaims;
import com.example.employeeattendance.common.security.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class AccessTokenServiceImpl implements AccessTokenService {
    private final JwtProperties jwtProperties;
    private final RedisTemplate<String, String> redisTemplate;

    public AccessTokenServiceImpl(JwtProperties jwtProperties, RedisTemplate<String, String> redisTemplate) {
        this.jwtProperties = jwtProperties;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public String createToken(CurrentUser user) {
        Objects.requireNonNull(user, "user");
        if (user.roles() == null || user.roles().isEmpty()) {
            throw new IllegalArgumentException("roles cannot be empty");
        }

        Instant now = Instant.now();
        Instant exp = now.plusSeconds(jwtProperties.getTtlSeconds());
        String jti = UUID.randomUUID().toString();

        Set<String> roleNames = user.roles().stream().map(Enum::name).collect(Collectors.toSet());

        String token = Jwts.builder()
                .setIssuer(jwtProperties.getIssuer())
                .setSubject(String.valueOf(user.userId()))
                .setId(jti)
                .claim("username", user.username())
                .claim("departmentId", user.departmentId())
                .claim("roles", roleNames)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(signingKey(), SignatureAlgorithm.HS256)
                .compact();
        long seconds = Duration.between(now, exp).getSeconds();
        if (seconds <= 0) {
            seconds = 1;
        }
        redisTemplate.opsForValue().set("jwt:token:" + jti, token, seconds, TimeUnit.SECONDS);

        return token;
    }

    @Override
    public JwtClaims parseAndValidate(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(signingKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        String jti = claims.getId();
        if (jti == null || jti.isBlank()) {
            throw new IllegalArgumentException("jti missing");
        }
        String tokenKey = "jwt:token:" + jti;
        Boolean hasToken = redisTemplate.hasKey(tokenKey);
        if (!hasToken) {
            throw new IllegalArgumentException("token 已失效或未登录");
        }
        String blacklistKey = blacklistKey(jti);
        Boolean exists = redisTemplate.hasKey(blacklistKey);
        if (exists) {
            throw new IllegalArgumentException("token is blacklisted");
        }

        Long userId = Long.valueOf(claims.getSubject());
        String username = claims.get("username", String.class);
        Long departmentId = claims.get("departmentId", Long.class);

        Object rawRoles = claims.get("roles");
        Set<String> roleNames;
        if (rawRoles instanceof Set<?> set) {
            roleNames = set.stream().filter(Objects::nonNull).map(Object::toString).collect(Collectors.toSet());
        } else if (rawRoles instanceof Collection<?> col) {
            roleNames = col.stream().filter(Objects::nonNull).map(Object::toString).collect(Collectors.toSet());
        } else {
            roleNames = Set.of();
        }
        Set<Roles> roles = roleNames.stream().map(Roles::valueOf).collect(Collectors.toSet());

        Date exp = claims.getExpiration();
        Instant expInstant = exp == null ? Instant.now() : exp.toInstant();

        return new JwtClaims(jti, userId, username, departmentId, roles, expInstant);
    }

    @Override
    public void logout(String token, Duration ttl) {
        try {
            JwtClaims claims = parseAndValidate(token);
            Instant exp = claims.expiration();
            Instant now = Instant.now();
            long seconds = Duration.between(now, exp).getSeconds();
            if (seconds <= 0) {
                seconds = 1;
            }
            redisTemplate.opsForValue().set(blacklistKey(claims.jti()), "1", seconds, TimeUnit.SECONDS);
        } catch (Exception ignored) {
            // 已经失效/解析失败也不阻断 logout
        }
    }

    private String blacklistKey(String jti) {
        return "jwt:blacklist:" + jti;
    }

    private java.security.Key signingKey() {
        byte[] secret = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        byte[] digest = sha256(secret);
        return Keys.hmacShaKeyFor(digest);
    }

    private byte[] sha256(byte[] in) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return md.digest(in);
        } catch (Exception e) {
            throw new IllegalStateException("sha256 failed", e);
        }
    }
}
