package com.undercontroll.domain.model.market;

import java.util.Optional;

public record ProductKey(String value) {

    public ProductKey {
        if (value == null || value.length() > MarketSlug.MAX_PRODUCT_KEY_LENGTH
                || !value.matches("[a-z0-9-]+:[a-z0-9-]+")) {
            throw new IllegalArgumentException("Invalid market product key");
        }
    }

    public static Optional<ProductKey> of(String brand, String model) {
        String brandSlug = MarketSlug.slugify(brand);
        String modelSlug = MarketSlug.slugify(model);
        if (brandSlug == null || modelSlug == null) {
            return Optional.empty();
        }
        String key = brandSlug + ":" + modelSlug;
        return Optional.of(new ProductKey(key.substring(0, Math.min(key.length(), MarketSlug.MAX_PRODUCT_KEY_LENGTH))));
    }
}
