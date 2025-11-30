package com.auction.models.auction;

import jakarta.persistence.*;
import com.auction.models.user.User;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "bid_history")
@NoArgsConstructor
@Data
public class BidHistoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    private Auction auction;

    @ManyToOne
    private User owner;

    private BigDecimal sum;

    private Instant time;

    public BidHistoryItem(Bid bid) {
        this.sum = bid.getSum();
        this.owner = bid.getOwner();
        this.auction = bid.getAuction();
        this.time = bid.getTime();
    }
}

