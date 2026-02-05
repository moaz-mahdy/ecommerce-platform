package com.ecommerce.modules.product.infrastructure.persistence.rest;

import com.ecommerce.modules.product.application.dto.CreateProductCommand;
import com.ecommerce.modules.product.application.dto.ProductDto;
import com.ecommerce.modules.product.application.dto.SearchProductsQuery;
import com.ecommerce.modules.product.application.usecase.*;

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

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Products", description = "Product catalog APIs")
@Slf4j
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final GetProductByIdUseCase getProductByIdUseCase;
    private final PublishProductUseCase publishProductUseCase;
    private final SearchProductsUseCase searchProductsUseCase;

    @Operation(
            summary = "Create product",
            description = "Create a new product. Vendor only.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @PostMapping
    @PreAuthorize("hasAnyAuthority('VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<ProductDto>> createProduct(
            @Valid @RequestBody CreateProductCommand command
    ) {
        log.info("Create product request: {}", command.name());

        ProductDto product = createProductUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created successfully", product));
    }

    @Operation(
            summary = "Get product",
            description = "Get product details by ID"
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDto>> getProduct(
            @PathVariable String id
    ) {
        log.info("Get product request: {}", id);

        ProductDto product = getProductByIdUseCase.execute(id);

        return ResponseEntity.ok(ApiResponse.success(product));
    }

    @Operation(
            summary = "Publish product",
            description = "Publish a draft product. Vendor only.",
            security = @SecurityRequirement(name = "Bearer Authentication")
    )
    @PostMapping("/{id}/publish")
    @PreAuthorize("hasAnyAuthority('VENDOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<ProductDto>> publishProduct(
            @PathVariable String id
    ) {
        log.info("Publish product request: {}", id);

        ProductDto product = publishProductUseCase.execute(id);

        return ResponseEntity.ok(
                ApiResponse.success("Product published successfully", product)
        );
    }

    @Operation(
            summary = "Search products",
            description = "Search products with filters"
    )
    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductDto>>> searchProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String vendorId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Boolean inStock,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        log.info("Search products request");

        SearchProductsQuery query = new SearchProductsQuery(
                keyword,
                categoryId,
                vendorId,
                minPrice,
                maxPrice,
                null,
                brand,
                inStock,
                sortBy,
                sortDirection,
                page,
                size
        );

        List<ProductDto> products = searchProductsUseCase.execute(query);

        return ResponseEntity.ok(ApiResponse.success(products));
    }
}
