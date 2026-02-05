package com.ecommerce.modules.product.application.dto;

import com.ecommerce.modules.product.domain.model.ProductStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record ProductDto(
        String id,
        String name,
        String slug,
        String description,
        String shortDescription,
        String vendorId,
        String categoryId,
        Money basePrice,
        List<Image> images,
        List<Variant> variants,
        PhysicalProperties physicalProperties,
        ProductStatus status,
        String brand,
        Set<String> tags,
        Instant createdAt
) {

    public record Money(
            BigDecimal amount,
            String currency
    ) {}

    public record Image(
            String url,
            String altText,
            boolean isPrimary,
            int displayOrder
    ) {}

    public record Variant(
            String id,
            String sku,
            Money price,
            Map<String, String> attributes,
            boolean available,
            int stockQuantity
    ) {}

    public record PhysicalProperties(
            String weight,
            String dimensions
    ) {}
}
