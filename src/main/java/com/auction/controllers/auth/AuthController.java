package com.auction.controllers.auth;

import com.auction.services.auth.AuthService;
import com.auction.services.auth.TokenPair;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class AuthController {
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<TokenPair> register(@RequestBody RegisterDTO dto) {
        var tokenPair = authService.register(dto.getEmail(), dto.getName(), dto.getPassword());
        return ResponseEntity.status(HttpStatus.CREATED).body(tokenPair);
    }

    @GetMapping("/login")
    public ResponseEntity<TokenPair> login(@RequestBody LoginDTO dto) {
        var tokenPair = authService.login(dto.getEmail(), dto.getPassword());
        return ResponseEntity.ok(tokenPair);
    }

    @GetMapping("/refresh")
    public ResponseEntity<TokenPair> refresh(@RequestBody RefreshDTO dto) {
        var tokenPair = authService.refresh(dto.getRefreshToken());
        return ResponseEntity.ok(tokenPair);
    }

}
