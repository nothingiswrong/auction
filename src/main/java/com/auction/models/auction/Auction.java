package com.auction.models.auction;

import com.auction.models.product.Product;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.auction.models.user.User;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Auction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    private User owner;

    @ManyToOne
    private User winner;

    @OneToOne
    private Product product;

    private BigDecimal startPrice;

    private BigDecimal minStep;

    private BigDecimal buySum;

    private Instant auctionEndTime;

    @OneToMany(mappedBy = "auction", fetch = FetchType.LAZY)
    private List<Bid> bids;

    @Enumerated(EnumType.STRING)
    private AuctionStatus auctionStatus;
}
