package com.auction.services.order;

import com.auction.models.order.OrderStageTimeStamp;
import com.auction.services.product.ProductDetailsDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDTO {
    private long id;
    private ProductDetailsDTO product;
    private List<OrderStageTimeStamp> orderStages;
    private BigDecimal orderPrice;
}
