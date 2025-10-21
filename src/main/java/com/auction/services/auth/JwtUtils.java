package com.auction.services.auth;

import com.auction.models.user.UserRole;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Component
@Slf4j
public class JwtUtils {
    @Value("${jwt.secret}")
    private String jwtSecret;

    private static final long ONE_DAY = 1000 * 60 * 60 * 24;

    public JwtUtils(String jwtSecretString) {
        this.jwtSecret = jwtSecretString;
    }

    public JwtUtils() {}

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Long userId, String username, UserRole role) {
        return Jwts.builder()
                .id(userId.toString())
                .subject(username)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + ONE_DAY))
                .signWith(getSigningKey())
                .compact();
    }

    public CustomUserDetails getUserDetails(String token) throws IllegalArgumentException {
        var claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        var id = Long.parseLong(claims.getId());
        var role = claims.get("role").toString();
        return new CustomUserDetails(
                id,
                claims.getSubject(),
                "",
                 List.of(new SimpleGrantedAuthority("ROLE_" +role)));
    }

    public boolean validateJwt(String token) {
        try {
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            log.error(e.getMessage());
            return false;
        }
    }
}
