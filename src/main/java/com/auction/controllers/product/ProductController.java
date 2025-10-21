package com.auction.controllers.product;

import com.auction.services.auth.CustomUserDetails;
import com.auction.services.product.ProductCreationDTO;
import com.auction.services.product.ProductDetailsDTO;
import com.auction.services.product.ProductService;
import com.auction.services.product.ProductUpdateDTO;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/product")
@AllArgsConstructor
public class ProductController {
    private ProductService productService;

    @GetMapping("/{id}")
    public ResponseEntity<ProductDetailsDTO> getProduct(@PathVariable long id) {
        return ResponseEntity.ok(productService.getProduct(id));
    }

    @PostMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> createProduct(@RequestPart ProductCreationDTO dto,
                                                @RequestPart List<MultipartFile> images,
                                                @AuthenticationPrincipal CustomUserDetails userDetails) {
        var imageStreams = new ArrayList<InputStream>();
        try {
            for (var image: images) {
                imageStreams.add(image.getInputStream());
            }
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("Failed to get image from multipart");
        }
        dto.setImages(imageStreams);
        var productId = productService.createProduct(userDetails.getId(), dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(Long.toString(productId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateProduct(@RequestBody ProductUpdateDTO dto,
                                                @AuthenticationPrincipal CustomUserDetails userDetails) {
        productService.updateProduct(userDetails.getId(), dto);
        return ResponseEntity.ok("Created");
    }
}
