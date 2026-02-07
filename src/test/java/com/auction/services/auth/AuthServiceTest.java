package com.auction.services.auth;

import com.auction.models.user.UserRole;
import com.auction.repository.RefreshTokenRepository;
import com.auction.repository.UserRepository;
import com.auction.services.auth.exceptions.EmailOccupiedException;
import com.auction.services.auth.exceptions.LoginFailedException;
import com.auction.services.auth.exceptions.RefreshFailedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.sql.Ref;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.auction.models.user.User;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private JwtUtils jwtUtils = new JwtUtils("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx");

    private AuthService authService;

    @BeforeEach
    void initAuthService() {
        authService = new AuthServiceImpl(userRepository, passwordEncoder, refreshTokenRepository, jwtUtils);
    }

    @Test
    void registerSuccess() {
        var email = "abc@mail.ru";
        var password = "1234";
        var username = "Oleg";
        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenReturn(new User(1, username, UserRole.REGULAR, email,
                        "xxx", "", List.of()));
        var tokens = authService.register(email, username, password);
        assertFalse(tokens.getAccessToken().isEmpty());
        assertFalse(tokens.getRefreshToken().isEmpty());
    }

    @Test
    void registerFailed_DuplicateEmail() {
        var email = "abc@mail.ru";
        var password = "1234";
        var username = "Oleg";
        when(userRepository.existsByEmail(email)).thenReturn(true);
        assertThrows(EmailOccupiedException.class, () -> authService.register(email, username, password));
    }

    @Test
    void loginSuccess() {
        var email = "abc@mail.ru";
        var password = "1234";
        var username = "Oleg";
        var exUser = new User(1, username, UserRole.REGULAR, "",
                email, passwordEncoder.encode(password), List.of());
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(exUser));

        var tokens = authService.login(email, password);
        assertFalse(tokens.getAccessToken().isEmpty());
        assertFalse(tokens.getRefreshToken().isEmpty());
    }

    @Test
    void loginFailed_InvalidPassword() {
        var email = "abc@mail.ru";
        var password = "1234";
        var username = "Oleg";
        var exUser = new User(1, username, UserRole.REGULAR, "", email,
                passwordEncoder.encode("123323"), List.of());
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(exUser));

        assertThrows(LoginFailedException.class, () -> authService.login(email, password));
    }

    @Test
    void loginFailed_NoSuchUser() {
        var email = "abc@mail.ru";
        var password = "1234";
        var username = "Oleg";
        var exUser = new User(1, username, UserRole.REGULAR, "", email,
                passwordEncoder.encode("123323"), List.of());
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        assertThrows(LoginFailedException.class, () -> authService.login(email, password));
    }


    @Test
    void refreshSuccess() {
        var email = "abc@mail.ru";
        var username = "Oleg";
        var exUser = new User(1, username, UserRole.REGULAR, "", email,
                passwordEncoder.encode("123323"), List.of());
        var tokenEnt = new RefreshTokenEntity(1, "refresh", exUser, System.currentTimeMillis() + 1000L * 60 * 60);

        when(refreshTokenRepository.findByToken("refresh")).thenReturn(Optional.of(tokenEnt));
        var tokens = authService.refresh("refresh");
        assertFalse(tokens.getAccessToken().isEmpty());
        assertFalse(tokens.getRefreshToken().isEmpty());
    }

    @Test
    void refreshFailed_InvalidToken() {
        var email = "abc@mail.ru";
        var password = "1234";
        var username = "Oleg";
        var exUser = new User(1, username, UserRole.REGULAR, "", email,
                passwordEncoder.encode("123323"), List.of());
        var tokenEnt = new RefreshTokenEntity(1, "refresh", exUser, System.currentTimeMillis() + 1000L * 60 * 60);

        when(refreshTokenRepository.findByToken("refreshI")).thenReturn(Optional.empty());
        assertThrows(RefreshFailedException.class, () -> authService.refresh("refreshI"));
    }

    @Test
    void refreshFailed_TokenExpired() {
        var email = "abc@mail.ru";
        var password = "1234";
        var username = "Oleg";
        var exUser = new User(1, username, UserRole.REGULAR, "", email,
                passwordEncoder.encode("123323"), List.of());
        var tokenEnt = new RefreshTokenEntity(1, "refresh", exUser, System.currentTimeMillis() - 1000L * 60 * 60);

        when(refreshTokenRepository.findByToken("refreshI")).thenReturn(Optional.of(tokenEnt));
        assertThrows(RefreshFailedException.class, () -> authService.refresh("refreshI"));
    }


}