package com.auction.services.product;

import com.auction.exceptions.ForbiddenActionException;
import com.auction.exceptions.NotFoundException;
import com.auction.models.product.Product;
import com.auction.repository.ProductRepository;
import com.auction.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import com.auction.models.product.SaleStatus;

import java.util.ArrayList;

@Service
@AllArgsConstructor
public class ProductServiceImpl implements ProductService {
    private ProductRepository productRepository;
    private UserRepository userRepository;
    private ImagesStorage imagesStorage;

    @Override
    public ProductDetailsDTO getProduct(long productId) {
        var product = productRepository.findById(productId).orElseThrow(
                () -> new NotFoundException("Product not found"));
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

    @Override
    public long createProduct(long userId, ProductCreationDTO dto) {
        var product = new Product();
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setQuality(dto.getProductQuality());
        product.setSaleStatus(SaleStatus.ON_SALE);
        product.setSeller(userRepository.getReferenceById(userId));

        var imageUrls = new ArrayList<String>();
        for (var imageStream : dto.getImages()) {
            imageUrls.add(imagesStorage.saveImage(imageStream));
        }
        product.setImageUrls(imageUrls);
        return productRepository.save(product).getId();
    }

    @Override
    public void updateProduct(long userId, ProductUpdateDTO dto) {
        var product = productRepository.findById(dto.getId()).orElseThrow(
                () -> new NotFoundException("Product not found"));
        if (product.getSeller().getId() != userId) {
            throw new ForbiddenActionException("Can't update products of other sellers");
        }
        product.setPrice(dto.getPrice());
        product.setName(product.getName());
        product.setDescription(dto.getDescription());
        productRepository.save(product);
    }

    @Override
    public void deleteProduct(long userId, long productId) {
        throw new RuntimeException("Not implemented yet");
    }

    @Override
    public void addProductToCart(long userId, long productId) {
        if (!productRepository.existsById(productId)) {
            throw new NotFoundException(String.format("Product with id: %d not found", productId));
        }
        var user = userRepository.findById(userId).orElseThrow(
                () -> new NotFoundException(String.format("User with id: %d not found", userId))
        );
        user.getCartProducts().add(productRepository.getReferenceById(productId));
        userRepository.save(user);
    }
}
