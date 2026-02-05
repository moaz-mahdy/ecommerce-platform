package com.ecommerce.modules.product.domain.repository;

import com.ecommerce.modules.product.domain.model.Product;
import com.ecommerce.modules.product.domain.model.ProductStatus;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(String id);

    Optional<Product> findBySlug(String slug);

    List<Product> findByVendorId(String vendorId);

    List<Product> findByCategoryId(String categoryId);

    List<Product> findByStatus(ProductStatus status);

    List<Product> findPublishedProducts();

    boolean existsById(String id);

    void delete(Product product);
}
