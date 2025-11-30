package com.auction.repository;

import com.auction.models.auction.BidHistoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public interface BidHistoryRepository extends JpaRepository<BidHistoryItem, Long> {
    Optional<BidHistoryItem> findTopByAuctionIdAndOwnerIdAndTimeLessThanOrderByTimeDesc(long auctionId, long ownerId, Instant time);

    Stream<BidHistoryItem> findAllByAuctionId(long auctionId);

    List<BidHistoryItem> findTop10ByAuctionIdOrderBySumDesc(long auctionId);

    Optional<BidHistoryItem> findTopByAuctionIdOrderBySumDesc(long auctionId);

    Optional<BidHistoryItem> findTopByAuctionIdAndSumLessThanOrderBySumDesc(Long auctionId, BigDecimal maxSum);


}
