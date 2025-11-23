package com.auction.services.auction;

import java.math.BigDecimal;

public interface AuctionService {
    long startAuction(long userId, AuctionStartDTO auctionStartDTO);

    void cancelAuction(long userId, long auctionId);

    void makeBid(long userId, long auctionId, BigDecimal sum);

    void buyAuction(long userId, long auctionId);

    AuctionDTO getAuction(long auctionId);

    void finishAuctionByTime(long auctionId);
}
