package com.auction.services.wallet.exceptions;

public class BalanceReservationException extends RuntimeException {
    public BalanceReservationException(String message) {
        super(message);
    }
}
