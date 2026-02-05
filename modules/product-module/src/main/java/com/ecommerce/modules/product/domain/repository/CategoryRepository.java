package com.ecommerce.modules.product.domain.repository;

import com.ecommerce.modules.product.domain.model.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository {

    Category save(Category category);

    Optional<Category> findById(String id);

    Optional<Category> findBySlug(String slug);

    List<Category> findRootCategories();

    List<Category> findByParentId(String parentId);

    List<Category> findActiveCategories();

    boolean existsById(String id);

    void delete(Category category);
}
