package com.auction.repository;

import com.auction.models.order.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    boolean existsByProductId(long productId);
    List<Order> findByOwnerId(long userId);
}
