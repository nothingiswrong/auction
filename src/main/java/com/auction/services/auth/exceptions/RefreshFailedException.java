package com.auction.services.auth.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class RefreshFailedException extends RuntimeException {
    public RefreshFailedException(String message) {
        super(message);
    }
}
