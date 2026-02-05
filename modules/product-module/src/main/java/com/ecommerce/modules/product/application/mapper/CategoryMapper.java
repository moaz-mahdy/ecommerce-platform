package com.ecommerce.modules.product.application.mapper;

import com.ecommerce.modules.product.application.dto.CategoryDto;
import com.ecommerce.modules.product.domain.model.Category;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class CategoryMapper {

    public CategoryDto toDto(Category category) {
        return new CategoryDto(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getParentCategoryId(),
                Collections.emptyList(),
                category.getDisplayOrder(),
                category.isActive()
        );
    }
}
