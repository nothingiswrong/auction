package com.auction.services.auth;

import com.auction.models.user.UserRole;
import com.auction.repository.RefreshTokenRepository;
import com.auction.repository.UserRepository;
import com.auction.models.user.User;
import com.auction.services.auth.exceptions.EmailOccupiedException;
import com.auction.services.auth.exceptions.LoginFailedException;
import com.auction.services.auth.exceptions.RefreshFailedException;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private RefreshTokenRepository refreshTokenRepository;
    private JwtUtils jwtUtils;

    private static final long ONE_MONTH = 1000L * 60 * 60 * 24 * 30;

    @Override
    public TokenPair register(String email, String userName, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new EmailOccupiedException(String.format("Email %s is already occupied", email));
        }
        var passwordHash = passwordEncoder.encode(password);
        var user = new User();
        user.setName(userName);
        user.setEmail(email);
        user.setPasswordHash(passwordHash);
        user = userRepository.save(user);

        var accessToken = jwtUtils.generateToken(user.getId(), userName, UserRole.REGULAR);
        var refreshToken = generateRefreshToken();
        var refreshTokenEntity = new RefreshTokenEntity();
        refreshTokenEntity.setUser(user);
        refreshTokenEntity.setToken(refreshToken);
        refreshTokenEntity.setExpiresAt(System.currentTimeMillis() + ONE_MONTH);
        refreshTokenRepository.save(refreshTokenEntity);

        return new TokenPair(accessToken, refreshToken);
    }

    @Override
    public TokenPair login(String email, String password) {
        var user = userRepository.findByEmail(email).orElseThrow(
                () -> new LoginFailedException("Failed to login. Wrong email or password"));
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new LoginFailedException("Failed to login. Wrong email or password");
        }
        var updatedRefreshToken = generateRefreshToken();
        refreshTokenRepository.updateTokenByUserId(user.getId(),updatedRefreshToken, System.currentTimeMillis() + ONE_MONTH);

        return new TokenPair(jwtUtils.generateToken(user.getId(), user.getName(), user.getRole()), updatedRefreshToken);
    }

    @Override
    public TokenPair refresh(String refreshToken) {
        var tokenEntity = refreshTokenRepository.findByToken(refreshToken).orElseThrow(
                () -> new RefreshFailedException("Failed to refresh token, invalid data provided.")
        );
        if (tokenEntity.getExpiresAt() < System.currentTimeMillis()) {
            throw new RefreshFailedException("Failed to refresh token, token expired.");
        }
        var updatedRefreshToken = generateRefreshToken();
        tokenEntity.setToken(updatedRefreshToken);
        refreshTokenRepository.save(tokenEntity);

        return new TokenPair(jwtUtils.generateToken(tokenEntity.getUser().getId(), tokenEntity.getUser().getName(),
                tokenEntity.getUser().getRole()), updatedRefreshToken);
    }

    private String generateRefreshToken() {
        return UUID.randomUUID().toString();
    }
}
