package com.practice.wishlist.integration.marketplace;

import com.practice.wishlist.dto.request.ProductMetadata;

public interface MarketplaceProvider {

    boolean supports(String url);
    ProductMetadata fetchProduct(String url);
}
