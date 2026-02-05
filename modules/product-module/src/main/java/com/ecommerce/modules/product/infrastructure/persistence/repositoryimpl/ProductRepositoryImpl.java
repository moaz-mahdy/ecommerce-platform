package com.ecommerce.modules.product.infrastructure.persistence.repositoryimpl;

import com.ecommerce.modules.product.domain.model.Product;
import com.ecommerce.modules.product.domain.model.ProductStatus;
import com.ecommerce.modules.product.domain.repository.ProductRepository;
import com.ecommerce.modules.product.infrastructure.persistence.entity.ProductEntity;
import com.ecommerce.modules.product.infrastructure.persistence.mapper.ProductEntityMapper;
import com.ecommerce.modules.product.infrastructure.persistence.repository.ProductJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Repository
@RequiredArgsConstructor
public class ProductRepositoryImpl implements ProductRepository {

    private final ProductJpaRepository jpaRepository;
    private final ProductEntityMapper mapper;

    @Override
    public Product save(Product product) {
        log.debug("Saving product: {}", product.getId());

        ProductEntity entity = mapper.toEntity(product);
        ProductEntity saved = jpaRepository.save(entity);

        log.debug("Product saved successfully: {}", saved.getId());

        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Product> findById(String id) {
        log.debug("Finding product by ID: {}", id);

        return jpaRepository.findByIdWithDetails(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Product> findBySlug(String slug) {
        log.debug("Finding product by slug: {}", slug);

        return jpaRepository.findBySlug(slug)
                .map(mapper::toDomain);
    }

    @Override
    public List<Product> findByVendorId(String vendorId) {
        log.debug("Finding products for vendor: {}", vendorId);

        return jpaRepository.findByVendorId(vendorId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> findByCategoryId(String categoryId) {
        log.debug("Finding products for category: {}", categoryId);

        return jpaRepository.findByCategoryId(categoryId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> findByStatus(ProductStatus status) {
        return jpaRepository.findByStatus(status).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> findPublishedProducts() {
        return jpaRepository.findPublishedProducts().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(String id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public void delete(Product product) {
        log.debug("Deleting product: {}", product.getId());

        ProductEntity entity = mapper.toEntity(product);
        jpaRepository.delete(entity);
    }
}
