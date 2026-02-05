package com.ecommerce.modules.product.application.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateCategoryCommand(

        @NotBlank(message = "Category name is required")
        String name,

        String description,

        String parentCategoryId
) {
}
