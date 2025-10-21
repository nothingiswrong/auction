package com.auction.services.product;

import com.auction.models.product.ProductQuality;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductCreationDTO {
    private String name;
    private BigDecimal price;
    private String description;
    private List<InputStream> images;
    private ProductQuality productQuality;
}
