package com.ecommerce.modules.product.application.usecase;

import com.ecommerce.modules.product.application.dto.CreateProductCommand;
import com.ecommerce.modules.product.application.dto.ProductDto;
import com.ecommerce.modules.product.application.mapper.ProductMapper;
import com.ecommerce.modules.product.domain.model.Product;
import com.ecommerce.modules.product.domain.model.ProductVariant;
import com.ecommerce.modules.product.domain.repository.CategoryRepository;
import com.ecommerce.modules.product.domain.repository.ProductRepository;
import com.ecommerce.modules.product.domain.valueobject.Dimensions;
import com.ecommerce.modules.product.domain.valueobject.ProductImage;
import com.ecommerce.modules.product.domain.valueobject.SKU;
import com.ecommerce.modules.product.domain.valueobject.Weight;
import com.ecommerce.shared.application.event.EventPublisher;
import com.ecommerce.shared.application.usecase.UseCase;
import com.ecommerce.shared.domain.exception.DomainException;
import com.ecommerce.shared.domain.exception.NotFoundException;
import com.ecommerce.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

import java.util.Currency;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class CreateProductUseCase {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final EventPublisher eventPublisher;
    private final ProductMapper productMapper;

    @Transactional
    public ProductDto execute(CreateProductCommand command) {
        log.info("Creating product: {}", command.name());

        String vendorId = getCurrentVendorId();

        if (!categoryRepository.existsById(command.categoryId())) {
            throw new NotFoundException("Category", command.categoryId());
        }

        Currency currency = command.currency() != null
                ? Currency.getInstance(command.currency())
                : Money.EGP;
        Money basePrice = new Money(command.price(), currency);

        Product product = Product.create(
                command.name(),
                command.description(),
                vendorId,
                command.categoryId(),
                basePrice
        );

        if (command.brand() != null) {
            product.setBrand(command.brand());
        }

        if (command.tags() != null) {
            command.tags().forEach(product::addTag);
        }

        if (command.weight() != null && command.weightUnit() != null) {
            Weight weight = new Weight(command.weight(), command.weightUnit());
            product.setWeight(weight);
        }

        if (command.length() != null && command.width() != null &&
                command.height() != null && command.dimensionUnit() != null) {
            Dimensions dimensions = new Dimensions(
                    command.length(),
                    command.width(),
                    command.height(),
                    command.dimensionUnit()
            );
            product.setDimensions(dimensions);
        }

        if (command.images() != null && !command.images().isEmpty()) {
            Product finalProduct = product;
            command.images().forEach(imgDto -> {
                ProductImage image = new ProductImage(
                        imgDto.url(),
                        imgDto.altText(),
                        imgDto.isPrimary(),
                        imgDto.displayOrder()
                );
                finalProduct.addImage(image);
            });
        }

        if (command.variants() != null && !command.variants().isEmpty()) {
            Product finalProduct1 = product;
            command.variants().forEach(variantDto -> {
                SKU sku = new SKU(variantDto.sku());
                Money variantPrice = variantDto.price() != null
                        ? new Money(variantDto.price(), currency)
                        : basePrice;

                ProductVariant variant = ProductVariant.create(
                        finalProduct1.getId(),
                        sku,
                        variantPrice,
                        variantDto.attributes()
                );

                variant.updateStock(variantDto.stockQuantity());
                finalProduct1.addVariant(variant);
            });
        } else {
            SKU defaultSku = new SKU(generateDefaultSku(command.name()));
            ProductVariant defaultVariant = ProductVariant.create(
                    product.getId(),
                    defaultSku,
                    basePrice,
                    null
            );
            product.addVariant(defaultVariant);
        }

        product = productRepository.save(product);
        eventPublisher.publishAll(product.getDomainEvents());
        product.clearDomainEvents();
        log.info("Product created successfully: {}", product.getId());

        return productMapper.toDto(product);
    }

    private String getCurrentVendorId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new DomainException("User not authenticated");
        }
        return (String) auth.getPrincipal();
    }

    private String generateDefaultSku(String productName) {
        String prefix = productName.substring(0, Math.min(3, productName.length()))
                .toUpperCase()
                .replaceAll("[^A-Z0-9]", "");
        long timestamp = System.currentTimeMillis() % 100000;
        return String.format("%s-%05d", prefix, timestamp);
    }
}
