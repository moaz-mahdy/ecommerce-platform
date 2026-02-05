package com.ecommerce.modules.product.application.usecase;

import com.ecommerce.modules.product.application.dto.ProductDto;
import com.ecommerce.modules.product.application.mapper.ProductMapper;
import com.ecommerce.modules.product.domain.model.Product;
import com.ecommerce.modules.product.domain.repository.ProductRepository;
import com.ecommerce.shared.application.usecase.UseCase;
import com.ecommerce.shared.domain.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class GetProductByIdUseCase {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Transactional(readOnly = true)
    public ProductDto execute(String productId) {
        log.debug("Getting product: {}", productId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product", productId));

        return productMapper.toDto(product);
    }
}
