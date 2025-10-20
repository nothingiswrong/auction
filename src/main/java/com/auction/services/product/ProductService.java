package com.auction.services.product;

public interface ProductService {
    ProductDTO getProduct(long productId);

    long createProduct(long userId, ProductCreationDTO dto);

    void updateProduct(long userId, ProductUpdateDTO dto);

    void deleteProduct(long userId, long productId);
}
