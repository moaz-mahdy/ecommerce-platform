package com.ecommerce.modules.product.application.mapper;

import com.ecommerce.modules.product.application.dto.ProductDto;
import com.ecommerce.modules.product.domain.model.Product;
import com.ecommerce.modules.product.domain.model.ProductVariant;
import com.ecommerce.modules.product.domain.valueobject.ProductImage;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class ProductMapper {

    public ProductDto toDto(Product product) {
        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getDescription(),
                product.getShortDescription(),
                product.getVendorId(),
                product.getCategoryId(),
                toMoneyDto(product.getBasePrice()),
                product.getImages().stream()
                        .map(this::toImageDto)
                        .collect(Collectors.toList()),
                product.getVariants().stream()
                        .map(this::toVariantDto)
                        .collect(Collectors.toList()),
                toPhysicalPropertiesDto(product),
                product.getStatus(),
                product.getBrand(),
                product.getTags(),
                null
        );
    }

    private ProductDto.Money toMoneyDto(com.ecommerce.shared.domain.valueobject.Money money) {
        return new ProductDto.Money(
                money.amount(),
                money.currency().getCurrencyCode()
        );
    }

    private ProductDto.Image toImageDto(ProductImage image) {
        return new ProductDto.Image(
                image.url(),
                image.altText(),
                image.isPrimary(),
                image.displayOrder()
        );
    }

    private ProductDto.Variant toVariantDto(ProductVariant variant) {
        return new ProductDto.Variant(
                variant.getId(),
                variant.getSku().value(),
                toMoneyDto(variant.getPrice()),
                variant.getAttributes(),
                variant.isAvailable(),
                variant.getStockQuantity()
        );
    }

    private ProductDto.PhysicalProperties toPhysicalPropertiesDto(Product product) {
        String weight = product.getWeight() != null
                ? product.getWeight().format()
                : null;
        String dimensions = product.getDimensions() != null
                ? product.getDimensions().format()
                : null;

        return new ProductDto.PhysicalProperties(weight, dimensions);
    }
}
