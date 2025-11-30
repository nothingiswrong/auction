package com.auction.services.order;

import com.auction.models.order.Order;

import java.util.List;

public interface OrderService {
    long createOrder(long userId, long productId);

    long createAuctionPrizeOrder(long userId, long productId);

    Order getOrder(long userId, long orderId);

    List<OrderDTO> getUsersOrders(long userId);

    long createOrderAndPay(long userId, long productId);

    void payForOrder(long userId, long orderId);

    void deleteOrderByOrderId(long orderId);

    void deleteUsersOrderByProductId(long userId, long productId);
}
