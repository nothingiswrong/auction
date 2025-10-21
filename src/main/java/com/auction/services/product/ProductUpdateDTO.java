package com.auction.services.product;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ProductUpdateDTO {
    private long id;
    private String name;
    private BigDecimal price;
    private String description;
}
