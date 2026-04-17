package com.example.employeeattendance.infra.security;

import com.example.employeeattendance.common.security.AccessTokenService;
import com.example.employeeattendance.common.security.CurrentUser;
import com.example.employeeattendance.common.security.JwtClaims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private final AccessTokenService tokenService;

    public JwtAuthenticationFilter(AccessTokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        log.info(request.getMethod() + " " + request.getRequestURI() + " authorization：" + authorization);
        if (authorization == null || authorization.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = extractBearerToken(authorization);
        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            JwtClaims claims = tokenService.parseAndValidate(token);
            CurrentUser principal = new CurrentUser(
                    claims.userId(),
                    claims.username(),
                    claims.departmentId(),
                    claims.roles()
            );

            Collection<GrantedAuthority> authorities = claims.roles().stream()
                    .filter(Objects::nonNull)
                    .map(r -> new SimpleGrantedAuthority(r.authority()))
                    .collect(Collectors.toList());

            Authentication auth = new UsernamePasswordAuthenticationToken(
                    principal,
                    null,
                    authorities
            );
            ((UsernamePasswordAuthenticationToken) auth).setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(auth);
        } catch (Exception e) {
            log.error("JWT 解析失败，不认证", e);
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

    private String extractBearerToken(String authorization) {
        String v = authorization.trim();
        if (v.regionMatches(true, 0, "Bearer", 0, "Bearer".length())) {
            // Bearer <token>
            String[] parts = v.split(" ", 2);
            if (parts.length == 2) {
                return parts[1];
            }
        }
        return null;
    }
}

