package com.auction.services.auction;

public class IllegalAuctionStateException extends RuntimeException
{
    public IllegalAuctionStateException(String message) {
        super(message);
    }
}
