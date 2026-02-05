package com.ecommerce.modules.product.infrastructure.persistence.mapper;

import com.ecommerce.modules.product.domain.model.Category;
import com.ecommerce.modules.product.infrastructure.persistence.entity.CategoryEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class CategoryEntityMapper {

    public CategoryEntity toEntity(Category category) {
        CategoryEntity entity = new CategoryEntity();

        entity.setId(category.getId());
        entity.setName(category.getName());
        entity.setSlug(category.getSlug());
        entity.setDescription(category.getDescription());
        entity.setParentCategoryId(category.getParentCategoryId());
        entity.setDisplayOrder(category.getDisplayOrder());
        entity.setActive(category.isActive());

        if (!category.getChildCategoryIds().isEmpty()) {
            entity.setChildCategoryIds(
                    String.join(",", category.getChildCategoryIds())
            );
        } else {
            entity.setChildCategoryIds("");
        }

        return entity;
    }

    public Category toDomain(CategoryEntity entity) {
        List<String> childIds = new ArrayList<>();
        if (entity.getChildCategoryIds() != null && !entity.getChildCategoryIds().isBlank()) {
            childIds = Arrays.stream(entity.getChildCategoryIds().split(","))
                    .map(String::trim)
                    .collect(Collectors.toList());
        }

        return Category.reconstitute(
                entity.getId(),
                entity.getName(),
                entity.getSlug(),
                entity.getDescription(),
                entity.getParentCategoryId(),
                childIds,
                entity.getDisplayOrder(),
                entity.isActive()
        );
    }
}
