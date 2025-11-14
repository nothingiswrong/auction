package com.auction.models.order;

import com.auction.models.product.Product;
import com.auction.models.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    private User owner;

    private BigDecimal orderPrice;

    @ElementCollection
    @CollectionTable
    private List<OrderStageTimeStamp> orderStages;

    @Enumerated(EnumType.STRING)
    private OrderStage currentStage;
}
