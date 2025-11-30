package com.auction.services.product.mapper;

import com.auction.models.product.Product;
import com.auction.services.product.ProductDetailsDTO;
import com.auction.services.product.SellerDTO;

public class ProductMapper {
    public static ProductDetailsDTO toDto(Product product) {
        return new ProductDetailsDTO(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getDescription(),
                product.getQuality(),
                product.getImageUrls(),
                new SellerDTO(
                        product.getSeller().getId(),
                        product.getSeller().getName(),
                        product.getSeller().getProfileImageUrl()
                )
        );
    }
    public static Product toEntity(ProductDetailsDTO productDetailsDTO) {
        return null;
    }
}
