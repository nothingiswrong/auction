package com.auction.services.auth.exceptions;

public class EmailOccupiedException extends RuntimeException {
    public EmailOccupiedException(String message) {
        super(message);
    }
}
