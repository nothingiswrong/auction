package com.auction.services.product;

import java.io.InputStream;

public interface ImagesStorage {
    String saveImage(InputStream imageStream);
    void deleteImage(String imageUrl);
}
