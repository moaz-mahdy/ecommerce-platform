package com.ecommerce.modules.product.application.usecase;

import com.ecommerce.modules.product.application.dto.ProductDto;
import com.ecommerce.modules.product.application.mapper.ProductMapper;
import com.ecommerce.modules.product.domain.model.Product;
import com.ecommerce.modules.product.domain.repository.ProductRepository;
import com.ecommerce.shared.application.event.EventPublisher;
import com.ecommerce.shared.application.usecase.UseCase;
import com.ecommerce.shared.domain.exception.DomainException;
import com.ecommerce.shared.domain.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class PublishProductUseCase {

    private final ProductRepository productRepository;
    private final EventPublisher eventPublisher;
    private final ProductMapper productMapper;

    @Transactional
    public ProductDto execute(String productId) {
        log.info("Publishing product: {}", productId);
        String vendorId = getCurrentVendorId();
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Product", productId));

        if (!product.belongsToVendor(vendorId)) {
            throw new DomainException("You don't have permission to publish this product");
        }

        product.publish();
        product = productRepository.save(product);
        eventPublisher.publishAll(product.getDomainEvents());
        product.clearDomainEvents();

        log.info("Product published successfully: {}", productId);

        return productMapper.toDto(product);
    }

    private String getCurrentVendorId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (String) auth.getPrincipal();
    }
}
