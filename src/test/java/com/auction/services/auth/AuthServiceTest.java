package com.auction.services.auth;

import com.auction.models.user.UserRole;
import com.auction.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import  com.auction.models.user.User;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void register() {
        var email = "abc@mail.ru";
        var password = "1234";
        var username = "Oleg";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class)))
                .thenReturn(new User(1, username, UserRole.REGULAR, "", email,
                        "xxx", "", List.of()));
        var tokens = authService.register(email, username, password);
        assertFalse(tokens.getAccessToken().isEmpty());
        assertFalse(tokens.getRefreshToken().isEmpty());
    }

    @Test
    void login() {
    }

    @Test
    void refresh() {
    }
}