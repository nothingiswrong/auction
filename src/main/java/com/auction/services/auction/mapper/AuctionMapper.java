package com.auction.services.auction.mapper;

import com.auction.models.auction.Auction;
import com.auction.models.auction.AuctionStatus;
import com.auction.repository.BidHistoryRepository;
import com.auction.services.auction.AuctionDTO;
import com.auction.services.product.mapper.ProductMapper;

import java.util.ArrayList;

public class AuctionMapper {

    public static AuctionDTO toDto(Auction auction, BidHistoryRepository bidHistoryRepository) {
        var dto = new AuctionDTO(
                auction.getId(),
                ProductMapper.toDto(auction.getProduct()),
                auction.getBuySum(),
                auction.getStartPrice(),
                auction.getMinStep(),
                auction.getAuctionEndTime(),
                new ArrayList<>()
        );
        if (auction.getAuctionStatus() == AuctionStatus.FINISHED_BY_TIME
                || auction.getAuctionStatus() == AuctionStatus.FINISHED_WITH_BUYOUT) {
            var bidHistoryItems = bidHistoryRepository.findTop10ByAuctionIdOrderBySumDesc(auction.getId());
            dto.setBidsHistory(bidHistoryItems);
        }
        return dto;
    }

}
