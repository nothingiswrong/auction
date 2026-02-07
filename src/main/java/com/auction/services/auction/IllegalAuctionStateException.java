package com.auction.services.auction;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class IllegalAuctionStateException extends RuntimeException
{
    public IllegalAuctionStateException(String message) {
        super(message);
    }
}
