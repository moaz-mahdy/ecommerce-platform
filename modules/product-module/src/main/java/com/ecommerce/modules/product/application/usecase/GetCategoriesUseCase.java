package com.ecommerce.modules.product.application.usecase;

import com.ecommerce.modules.product.application.dto.CategoryDto;
import com.ecommerce.modules.product.application.mapper.CategoryMapper;
import com.ecommerce.modules.product.domain.model.Category;
import com.ecommerce.modules.product.domain.repository.CategoryRepository;
import com.ecommerce.shared.application.usecase.UseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class GetCategoriesUseCase {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Transactional(readOnly = true)
    public List<CategoryDto> execute() {
        log.debug("Getting all categories");

        List<Category> categories = categoryRepository.findActiveCategories();

        return categories.stream()
                .map(categoryMapper::toDto)
                .collect(Collectors.toList());
    }
}
