package com.auction.services.auth.exceptions;

public class RefreshFailedException extends RuntimeException {
    public RefreshFailedException(String message) {
        super(message);
    }
}
