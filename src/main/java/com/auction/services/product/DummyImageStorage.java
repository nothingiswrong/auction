package com.auction.services.product;

import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
public class DummyImageStorage implements ImagesStorage{
    @Override
    public String saveImage(InputStream imageStream) {
        return "";
    }

    @Override
    public void deleteImage(String imageUrl) {

    }
}
