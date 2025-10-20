package com.auction.services.auth;


public interface AuthService {
    TokenPair register(String email, String userName, String password);
    TokenPair login(String email, String password);
    TokenPair refresh(long userId, String refreshToken);
}
