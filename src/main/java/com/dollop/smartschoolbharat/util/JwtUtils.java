package com.dollop.smartschoolbharat.util;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.dollop.smartschoolbharat.entity.User;
import com.dollop.smartschoolbharat.enums.TokenType;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Component
public class JwtUtils {

    @Value("${app.secret}")
    private String secret;

    private static final long LOGIN_TOKEN_EXPIRATION_MIN = 60;
    private static final long OTP_TOKEN_EXPIRATION_HOUR = 9;

    // ================= GENERIC TOKEN GENERATOR =================
    public String generateToken(Map<String, Object> claims,
                                String subject,
                                TokenType tokenType) {

        Date now = new Date();

        Date expiry = tokenType == TokenType.AUTH_TOKEN
                ? new Date(System.currentTimeMillis()
                + TimeUnit.MINUTES.toMillis(LOGIN_TOKEN_EXPIRATION_MIN))
                : new Date(System.currentTimeMillis()
                + TimeUnit.HOURS.toMillis(OTP_TOKEN_EXPIRATION_HOUR));

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .setIssuer("SmartSchoolBharat")
                .signWith(SignatureAlgorithm.HS256, secret.trim().getBytes())
                .compact();
    }

    // ================= LOGIN TOKEN =================
    public String generateLoginToken(User user) {

        Map<String, Object> claims = new HashMap<>();

        if (user.getRole() != null) {
            claims.put("role", user.getRole().name());
        }

        claims.put("tokenType", TokenType.AUTH_TOKEN.name());

        String subject = user.getEmail() != null
                ? user.getEmail()
                : user.getMobile();

        return generateToken(claims, subject, TokenType.AUTH_TOKEN);
    }

    // ================= GET CLAIMS =================
    private Claims getClaims(String token) {
        return Jwts.parser()
                .setSigningKey(secret.trim().getBytes())
                .parseClaimsJws(token)
                .getBody();
    }

    // ================= GET USERNAME =================
    public String getUsername(String token) {
        return getClaims(token).getSubject();
    }

    // ================= GET ROLE FROM TOKEN =================
    public String getRole(String token) {
        Object role = getClaims(token).get("role");
        return role != null ? role.toString() : null;
    }

    // ================= VALIDATE TOKEN =================
    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            final String username = getUsername(token);

            return username.equals(userDetails.getUsername())
                    && !isTokenExpired(token);

        } catch (Exception e) {
            return false;
        }
    }

    // ================= CHECK EXPIRY =================
    private boolean isTokenExpired(String token) {
        return getClaims(token)
                .getExpiration()
                .before(new Date());
    }
}