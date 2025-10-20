package com.auction.services.auth.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class EmailOccupiedException extends RuntimeException {
    public EmailOccupiedException(String message) {
        super(message);
    }
}
