package com.auction.repository;

import com.auction.models.auction.Bid;
import com.auction.models.auction.BidHistoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface BidHistoryRepository extends JpaRepository<BidHistoryItem, Long> {
    Optional<Bid> findTopByAuctionIdAndOwnerIdAndTimeLessThanOrderByTimeDesc(long auctionId, long ownerId, Instant time);

}
