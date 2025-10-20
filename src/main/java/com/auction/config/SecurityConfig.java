package com.auction.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

public class SecurityConfig {
    @Value("$jwt.secret")
    private String jwtSecret;

    @Bean(name = "jwtSecret")
    private String getJwtSecret() {
        return jwtSecret;
    }
}
