package com.auction.models.auction;

import jakarta.persistence.Entity;

@Entity
public class BidHistoryItem extends Bid {
    public BidHistoryItem(Bid bid) {
        super(bid.getId(), bid.getAuction(), bid.getOwner(), bid.getSum(), bid.getTime());
    }
}
