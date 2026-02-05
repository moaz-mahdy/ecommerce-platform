package com.ecommerce.modules.product.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record CreateProductCommand(

        @NotBlank(message = "Product name is required")
        String name,
        String description,
        @NotBlank(message = "Category ID is required")
        String categoryId,
        @NotNull(message = "Price is required")
        @Positive(message = "Price must be positive")
        BigDecimal price,
        String currency,
        String brand,
        List<String> tags,
        BigDecimal weight,
        String weightUnit,
        BigDecimal length,
        BigDecimal width,
        BigDecimal height,
        String dimensionUnit,
        List<ImageDto> images,
        List<VariantDto> variants
) {

    public record ImageDto(
            String url,
            String altText,
            boolean isPrimary,
            int displayOrder
    ) {}

    public record VariantDto(
            String sku,
            BigDecimal price,
            Map<String, String> attributes,
            int stockQuantity
    ) {}
}
