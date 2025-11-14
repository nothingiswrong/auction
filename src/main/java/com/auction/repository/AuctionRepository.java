package com.auction.repository;

import com.auction.models.auction.Auction;
import com.auction.models.auction.Bid;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.stream.Stream;

public interface AuctionRepository extends JpaRepository<Auction, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Auction a WHERE a.id = :auctionId ")
    Optional<Auction> findByIdWithLock(@Param("auctionId") long auctionId);

    @Query("SELECT b FROM Bid b where b.auction.id = :auctionId")
    Stream<Bid> findBidsById(@Param("auctionId") long auctionId);

}
