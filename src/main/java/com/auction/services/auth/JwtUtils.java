package com.auction.services.auth;

import com.auction.models.user.UserRole;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Component
@Slf4j
public class JwtUtils {
    private final SecretKey jwtSecret;
    private static final long ONE_DAY = 1000 * 60 * 60 * 24;

    public JwtUtils(@Qualifier("jwtSecret") String jwtSecretString) {
        System.out.println("AAAAAA");
        System.out.println(jwtSecretString);
        this.jwtSecret = Keys.hmacShaKeyFor(jwtSecretString.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Long userId, String username, UserRole role) {
        return Jwts.builder()
                .id(userId.toString())
                .subject(username)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + ONE_DAY))
                .signWith(jwtSecret)
                .compact();
    }

    public CustomUserDetails getUserDetails(String token) throws IllegalArgumentException {
        var claims = Jwts.parser()
                .verifyWith(jwtSecret)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        var id = Long.parseLong(claims.getId());
        if (!(claims.get("roles") instanceof List<?>)) {
            log.error("Failed to parse user roles {}", claims.get("roles"));
            throw new IllegalArgumentException("Failed to parse user roles");
        }
        var roles = (List<String>) claims.get("roles");
        return new CustomUserDetails(
                id,
                claims.getSubject(),
                "",
                roles.stream()
                        .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                        .toList());
    }

    public boolean validateJwt(String token) {
        try {
            Jwts.parser()
                    .verifyWith(jwtSecret)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            log.error(e.getMessage());
            return false;
        }
    }
}
