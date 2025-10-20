package com.auction.services.auth;

import com.auction.models.user.UserRole;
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
    private JwtUtils jwtUtils;

    @Override
    public TokenPair register(String email, String userName, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new EmailOccupiedException(String.format("Email %s is already occupied", email));
        }
        var passwordHash = passwordEncoder.encode(password);
        var refreshToken = generateRefreshToken();
        var user = new User();
        user.setName(userName);
        user.setEmail(email);
        user.setPasswordHash(passwordHash);

        var userId = userRepository.save(user).getId();
        var accessToken = jwtUtils.generateToken(userId, userName, UserRole.REGULAR);

        return new TokenPair(accessToken, refreshToken);
    }

    @Override
    public TokenPair login(String email, String password) {
        var user = userRepository.findByEmail(email).orElseThrow(
                () -> new LoginFailedException("Failed to login. Wrong email or password"));
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new LoginFailedException("Failed to login. Wrong email or password");
        }
        var newRefreshToken = generateRefreshToken();
        user.setRefreshToken(newRefreshToken);
        userRepository.save(user);

        return new TokenPair(jwtUtils.generateToken(user.getId(), user.getName(), user.getRole()), newRefreshToken);
    }

    @Override
    public TokenPair refresh(long userId, String refreshToken) {
        var user = userRepository.findById(userId).orElseThrow(
                () -> new RefreshFailedException("Failed to refresh token, invalid data provided."));
        if (!refreshToken.equals(user.getRefreshToken())) {
            throw new RefreshFailedException("Failed to refresh token, invalid data provided.");
        }
        var newRefreshToken = generateRefreshToken();
        user.setRefreshToken(refreshToken);
        userRepository.save(user);

        return new TokenPair(jwtUtils.generateToken(user.getId(), user.getName(), user.getRole()), newRefreshToken);
    }

    private String generateRefreshToken() {
        return UUID.randomUUID().toString();
    }
}
