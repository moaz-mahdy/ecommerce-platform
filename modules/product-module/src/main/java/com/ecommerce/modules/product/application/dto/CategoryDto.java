package com.ecommerce.modules.product.application.dto;

import java.util.List;

public record CategoryDto(
        String id,
        String name,
        String slug,
        String description,
        String parentCategoryId,
        List<CategoryDto> children,
        int displayOrder,
        boolean active
) {
}
