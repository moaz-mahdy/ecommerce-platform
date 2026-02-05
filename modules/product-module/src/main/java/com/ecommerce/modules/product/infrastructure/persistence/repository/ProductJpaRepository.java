package com.ecommerce.modules.product.infrastructure.persistence.repository;

import com.ecommerce.modules.product.domain.model.ProductStatus;
import com.ecommerce.modules.product.infrastructure.persistence.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductJpaRepository extends JpaRepository<ProductEntity, String> {

    Optional<ProductEntity> findBySlug(String slug);

    List<ProductEntity> findByVendorId(String vendorId);

    List<ProductEntity> findByCategoryId(String categoryId);

    List<ProductEntity> findByStatus(ProductStatus status);

    @Query("SELECT p FROM ProductEntity p WHERE p.status = 'PUBLISHED'")
    List<ProductEntity> findPublishedProducts();

    @Query("SELECT p FROM ProductEntity p " +
            "LEFT JOIN FETCH p.images " +
            "LEFT JOIN FETCH p.variants " +
            "WHERE p.id = :id")
    Optional<ProductEntity> findByIdWithDetails(@Param("id") String id);
}
