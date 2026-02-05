package com.ecommerce.modules.product.application.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.util.List;

public record UpdateProductCommand(

        @NotBlank(message = "Product name is required")
        String name,
        String description,
        @NotBlank(message = "Category ID is required")
        String categoryId,
        String brand,
        List<String> tags,
        BigDecimal weight,
        String weightUnit,
        BigDecimal length,
        BigDecimal width,
        BigDecimal height,
        String dimensionUnit
) {
}
