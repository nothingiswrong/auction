package com.auction.services.auction;

import com.auction.services.product.ProductDetailsDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuctionDTO {
    private long auctionId;

    private ProductDetailsDTO productDetailsDTO;

    private BigDecimal buySum;

    private BigDecimal startPrice;

    private BigDecimal minStep;


    private Instant auctionEndTime;

}
