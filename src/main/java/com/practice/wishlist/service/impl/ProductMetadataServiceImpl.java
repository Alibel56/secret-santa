package com.practice.wishlist.service.impl;

import com.practice.wishlist.dto.request.ProductMetadata;
import com.practice.wishlist.integration.marketplace.MarketplaceProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import com.practice.wishlist.service.ProductMetadataService;

@Service
@RequiredArgsConstructor
public class ProductMetadataServiceImpl implements ProductMetadataService {

    private final List<MarketplaceProvider> providers;

    @Override
    public ProductMetadata fetchProduct(String url) {

        MarketplaceProvider provider = providers.stream()
                .filter(p -> p.supports(url))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException(
                                "Unsupported marketplace URL"
                        )
                );

        return provider.fetchProduct(url);
    }
}
