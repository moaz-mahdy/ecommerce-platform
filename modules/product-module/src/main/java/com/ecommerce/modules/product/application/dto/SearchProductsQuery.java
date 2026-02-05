package com.ecommerce.modules.product.application.dto;

import java.math.BigDecimal;
import java.util.List;

public record SearchProductsQuery(
        String keyword,
        String categoryId,
        String vendorId,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        List<String> tags,
        String brand,
        Boolean inStock,
        String sortBy,
        String sortDirection,
        int page,
        int size
) {

    public SearchProductsQuery {
        if (page < 0) page = 0;
        if (size <= 0 || size > 100) size = 20;
    }
}
