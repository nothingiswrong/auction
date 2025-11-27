package com.auction.services.order;

import com.auction.exceptions.DuplicateException;
import com.auction.exceptions.NotFoundException;
import com.auction.models.order.Order;
import com.auction.models.order.OrderStage;
import com.auction.models.product.SaleStatus;
import com.auction.models.wallet.Wallet;
import com.auction.repository.OrderRepository;
import com.auction.repository.ProductRepository;
import com.auction.repository.UserRepository;
import com.auction.services.product.ProductDetailsDTO;
import com.auction.services.product.SellerDTO;
import com.auction.services.wallet.WalletService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class OrderServiceImpl implements OrderService {
    private ProductRepository productRepository;
    private UserRepository userRepository;
    private OrderRepository orderRepository;
    private WalletService walletService;

    @Override
    @Transactional
    public long createOrder(long userId, long productId) {
        var product = productRepository.findByIdWithLock(productId).orElseThrow(
                () -> new NotFoundException("Product not found")
        );
        if (product.getSaleStatus() != SaleStatus.ON_SALE) {
            throw new OrderStateException(String.format("Can't order a product with id %d. Status is %s", productId, product.getSaleStatus()));
        }
        if (orderRepository.existsByProductId(productId)) {
            throw new DuplicateException("Order already exists");
        }
        var order = new Order();
        order.setOrderPrice(product.getPrice());
        order.setProduct(product);
        order.setOwner(userRepository.getReferenceById(userId));
        order.setOrderStages(new ArrayList<>());
        order.setCurrentStage(OrderStage.WAITING_FOR_PAYMENT);
        return orderRepository.save(order).getId();
    }

    @Override
    public long createAuctionPrizeOrder(long userId, long productId) {
        return 0;
    }

    @Override
    public Order getOrder(long userId, long orderId) {
        return orderRepository.findById(orderId).orElseThrow(
                () -> new NotFoundException("Order not found")
        );
    }

    @Override
    public List<OrderDTO> getUsersOrders(long userId) {
        var orders = orderRepository.findByOwnerId(userId);
        return orders.stream().map(order ->
                new OrderDTO(order.getId(),
                        new ProductDetailsDTO(
                                order.getProduct().getId(),
                                order.getProduct().getName(),
                                order.getProduct().getPrice(),
                                order.getProduct().getDescription(),
                                order.getProduct().getQuality(),
                                order.getProduct().getImageUrls(),
                                new SellerDTO(
                                        order.getProduct().getSeller().getId(),
                                        order.getProduct().getSeller().getName(),
                                        order.getProduct().getSeller().getProfileImageUrl()
                                )
                        ), order.getOrderStages(), order.getOrderPrice())
        ).toList();
    }

    @Override
    public long createOrderAndPay(long userId, long productId) {
        var orderId = createOrder(userId, productId);
        payForOrder(userId, orderId);
        return orderId;
    }

    @Override
    @Transactional
    public void payForOrder(long userId, long orderId) {
        var order = orderRepository.findById(orderId).orElseThrow(
                () -> new NotFoundException(String.format("Order with id: %d not found", orderId))
        );
        walletService.commitReservedSum(userId, order.getProduct().getId());
        order.setCurrentStage(OrderStage.ON_THE_WAY);
    }
}
