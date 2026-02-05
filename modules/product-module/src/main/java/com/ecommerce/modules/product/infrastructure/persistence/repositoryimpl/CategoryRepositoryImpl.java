package com.ecommerce.modules.product.infrastructure.persistence.repositoryimpl;

import com.ecommerce.modules.product.domain.model.Category;
import com.ecommerce.modules.product.domain.repository.CategoryRepository;
import com.ecommerce.modules.product.infrastructure.persistence.entity.CategoryEntity;
import com.ecommerce.modules.product.infrastructure.persistence.mapper.CategoryEntityMapper;
import com.ecommerce.modules.product.infrastructure.persistence.repository.CategoryJpaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Repository
@RequiredArgsConstructor
public class CategoryRepositoryImpl implements CategoryRepository {

    private final CategoryJpaRepository jpaRepository;
    private final CategoryEntityMapper mapper;

    @Override
    public Category save(Category category) {
        log.debug("Saving category: {}", category.getId());

        CategoryEntity entity = mapper.toEntity(category);
        CategoryEntity saved = jpaRepository.save(entity);

        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Category> findById(String id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Category> findBySlug(String slug) {
        return jpaRepository.findBySlug(slug)
                .map(mapper::toDomain);
    }

    @Override
    public List<Category> findRootCategories() {
        return jpaRepository.findRootCategories().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Category> findByParentId(String parentId) {
        return jpaRepository.findByParentCategoryId(parentId).stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Category> findActiveCategories() {
        return jpaRepository.findActiveCategories().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(String id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public void delete(Category category) {
        CategoryEntity entity = mapper.toEntity(category);
        jpaRepository.delete(entity);
    }
}
