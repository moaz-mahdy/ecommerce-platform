package com.ecommerce.modules.product.infrastructure.persistence.rest;

import com.ecommerce.modules.product.application.dto.CategoryDto;
import com.ecommerce.modules.product.application.dto.CreateCategoryCommand;
import com.ecommerce.modules.product.application.usecase.CreateCategoryUseCase;
import com.ecommerce.modules.product.application.usecase.GetCategoriesUseCase;
import com.ecommerce.shared.infrastructure.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Categories", description = "Product category APIs")
@Slf4j
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CreateCategoryUseCase createCategoryUseCase;
    private final GetCategoriesUseCase getCategoriesUseCase;

    @Operation(
            summary = "Get categories",
            description = "Get all active categories (tree structure)"
    )
    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryDto>>> getCategories() {
        log.info("Get categories request");

        List<CategoryDto> categories = getCategoriesUseCase.execute();

        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @Operation(
            summary = "Create category",
            description = "Create a new category. Admin only.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryDto>> createCategory(
            @Valid @RequestBody CreateCategoryCommand command
    ) {
        log.info("Create category request: {}", command.name());

        CategoryDto category = createCategoryUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Category created successfully", category));
    }
}
