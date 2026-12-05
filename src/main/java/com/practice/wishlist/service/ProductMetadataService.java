package com.practice.wishlist.service;

import com.practice.wishlist.dto.request.ProductMetadata;

public interface ProductMetadataService {

    ProductMetadata fetchProduct(String url);
}