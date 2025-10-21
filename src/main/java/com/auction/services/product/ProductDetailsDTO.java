package com.auction.services.product;

import com.auction.models.product.ProductQuality;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDetailsDTO {
    private long id;
    private String name;
    private BigDecimal price;
    private String description;
    private ProductQuality productQuality;
    private List<String> imageUrls;
    private SellerDTO sellerDTO;
}
