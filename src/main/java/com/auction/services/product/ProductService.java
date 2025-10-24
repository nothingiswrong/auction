package com.auction.services.product;

public interface ProductService {
    ProductDetailsDTO getProduct(long productId);

    long createProduct(long userId, ProductCreationDTO dto);

    void updateProduct(long userId, ProductUpdateDTO dto);

    void deleteProduct(long userId, long productId);

    void addProductToCart(long userId, long productId);
}
