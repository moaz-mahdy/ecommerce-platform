package com.ecommerce.modules.product.application.usecase;

import com.ecommerce.modules.product.application.dto.ProductDto;
import com.ecommerce.modules.product.application.dto.SearchProductsQuery;
import com.ecommerce.modules.product.application.mapper.ProductMapper;
import com.ecommerce.modules.product.domain.model.Product;
import com.ecommerce.modules.product.domain.repository.ProductRepository;
import com.ecommerce.shared.application.usecase.UseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class SearchProductsUseCase {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Transactional(readOnly = true)
    public List<ProductDto> execute(SearchProductsQuery query) {
        log.debug("Searching products with query: {}", query);
        List<Product> products = productRepository.findPublishedProducts();

        if (query.categoryId() != null) {
            products = products.stream()
                    .filter(p -> p.getCategoryId().equals(query.categoryId()))
                    .collect(Collectors.toList());
        }

        if (query.vendorId() != null) {
            products = products.stream()
                    .filter(p -> p.getVendorId().equals(query.vendorId()))
                    .collect(Collectors.toList());
        }

        if (query.inStock() != null && query.inStock()) {
            products = products.stream()
                    .filter(Product::isAvailableForPurchase)
                    .collect(Collectors.toList());
        }

        return products.stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
    }
}
