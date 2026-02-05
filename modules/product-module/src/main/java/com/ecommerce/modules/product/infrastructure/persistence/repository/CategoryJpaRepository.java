package com.ecommerce.modules.product.infrastructure.persistence.repository;

import com.ecommerce.modules.product.infrastructure.persistence.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CategoryJpaRepository extends JpaRepository<CategoryEntity, String> {

    Optional<CategoryEntity> findBySlug(String slug);

    @Query("SELECT c FROM CategoryEntity c WHERE c.parentCategoryId IS NULL")
    List<CategoryEntity> findRootCategories();

    List<CategoryEntity> findByParentCategoryId(String parentId);

    @Query("SELECT c FROM CategoryEntity c WHERE c.active = true")
    List<CategoryEntity> findActiveCategories();
}
