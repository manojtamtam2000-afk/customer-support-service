package com.tcon.customer_support_service.common.security;

import com.tcon.customer_support_service.common.enums.UserRole;
import com.tcon.customer_support_service.common.exception.UnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;

@Component
public class SecurityUtil {

    private final HttpServletRequest request;

    // ⚠️ MUST MATCH auth-user-service EXACTLY
    private static final String SECRET = "my-super-secret-jwt-key-for-educonnect-platform-minimum-256-bits-required";

    private final Key key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    public SecurityUtil(HttpServletRequest request) {
        this.request = request;
    }

    // ✅ Extract claims
    private Claims getClaims() {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Missing or invalid Authorization header");
        }

        String token = authHeader.substring(7);

        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

        } catch (Exception e) {
            throw new UnauthorizedException("Invalid or expired token");
        }
    }

    // ✅ User ID
    public String getUserId() {
        return getClaims().getSubject();
    }

    // ✅ Role
    public UserRole getUserRole() {

        Object role = getClaims().get("role");

        if (role == null) return null;

        try {
            return UserRole.valueOf(role.toString().toUpperCase());
        } catch (Exception e) {
            return null;
        }
    }

    // 🔥 HELPERS

    public boolean isStudent() {
        return getUserRole() == UserRole.STUDENT;
    }

    public boolean isTeacher() {
        return getUserRole() == UserRole.TEACHER;
    }

    public boolean isParent() {
        return getUserRole() == UserRole.PARENT;
    }

    public boolean isEndUser() {
        return isStudent() || isTeacher() || isParent();
    }

    public boolean isCustomerSupport() {
        return getUserRole() == UserRole.MODERATOR;
    }

    public boolean isSupportAdmin() {
        return getUserRole() == UserRole.ADMIN;
    }
}