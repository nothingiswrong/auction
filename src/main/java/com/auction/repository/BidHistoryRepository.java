package com.auction.repository;

import com.auction.models.auction.BidHistoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BidHistoryRepository extends JpaRepository<BidHistoryItem, Long> {
}
