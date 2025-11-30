package com.auction.repository;

import com.auction.models.auction.Auction;
import com.auction.models.auction.Bid;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public interface BidRepository extends JpaRepository<Bid, Long> {
    Optional<Bid> findTopByAuctionOrderBySumDesc(Auction auction);
    Optional<Bid> findByOwnerId(long ownerId);
    Stream<Bid> findAllByAuctionIdAndOwnerIdNot(long auctionId, long ownerId);
    Stream<Bid> findAllByAuctionId(long auctionId);
    List<Bid> findByAuctionIdAndTimeGreaterThanEqual( long auctionId, Instant time);
    Optional<Bid> findTopByAuctionIdOrderBySumDesc(long auctionId);
}
