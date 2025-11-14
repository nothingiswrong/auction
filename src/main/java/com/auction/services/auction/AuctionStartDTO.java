package com.auction.services.auction;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuctionStartDTO {
    private long productId;
    private BigDecimal startPrice;
    private BigDecimal minStep;
    private BigDecimal buySum;
    private Instant auctionEndTime;
}
