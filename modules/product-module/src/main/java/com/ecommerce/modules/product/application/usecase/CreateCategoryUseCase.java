package com.ecommerce.modules.product.application.usecase;

import com.ecommerce.modules.product.application.dto.CategoryDto;
import com.ecommerce.modules.product.application.dto.CreateCategoryCommand;
import com.ecommerce.modules.product.application.mapper.CategoryMapper;
import com.ecommerce.modules.product.domain.model.Category;
import com.ecommerce.modules.product.domain.repository.CategoryRepository;
import com.ecommerce.shared.application.usecase.UseCase;
import com.ecommerce.shared.domain.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class CreateCategoryUseCase {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Transactional
    public CategoryDto execute(CreateCategoryCommand command) {
        log.info("Creating category: {}", command.name());

        Category category;

        if (command.parentCategoryId() == null) {
            category = Category.createRoot(command.name(), command.description());
        } else {
            Category parent = categoryRepository.findById(command.parentCategoryId())
                    .orElseThrow(() -> new NotFoundException("Category", command.parentCategoryId()));

            category = Category.createSubcategory(
                    command.name(),
                    command.description(),
                    command.parentCategoryId()
            );

            parent.addChild(category.getId());
            categoryRepository.save(parent);
        }

        category = categoryRepository.save(category);

        log.info("Category created: {}", category.getId());

        return categoryMapper.toDto(category);
    }
}
