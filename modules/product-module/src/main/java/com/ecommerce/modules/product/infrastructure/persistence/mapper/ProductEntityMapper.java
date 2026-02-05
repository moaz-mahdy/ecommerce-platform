package com.ecommerce.modules.product.infrastructure.persistence.mapper;

import com.ecommerce.modules.product.domain.model.Product;
import com.ecommerce.modules.product.domain.model.ProductVariant;
import com.ecommerce.modules.product.domain.valueobject.Dimensions;
import com.ecommerce.modules.product.domain.valueobject.ProductImage;
import com.ecommerce.modules.product.domain.valueobject.SKU;
import com.ecommerce.modules.product.domain.valueobject.Weight;
import com.ecommerce.modules.product.infrastructure.persistence.entity.ProductEntity;
import com.ecommerce.modules.product.infrastructure.persistence.entity.ProductImageEntity;
import com.ecommerce.modules.product.infrastructure.persistence.entity.ProductVariantEntity;
import com.ecommerce.shared.domain.valueobject.Money;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProductEntityMapper {

    private final ObjectMapper objectMapper;

    public ProductEntity toEntity(Product product) {
        ProductEntity entity = new ProductEntity();

        entity.setId(product.getId());
        entity.setName(product.getName());
        entity.setSlug(product.getSlug());
        entity.setDescription(product.getDescription());
        entity.setShortDescription(product.getShortDescription());
        entity.setVendorId(product.getVendorId());
        entity.setCategoryId(product.getCategoryId());

        entity.setBasePrice(product.getBasePrice().amount());
        entity.setCurrency(product.getBasePrice().currency().getCurrencyCode());

        if (product.getWeight() != null) {
            entity.setWeightValue(product.getWeight().value());
            entity.setWeightUnit(product.getWeight().unit());
        }

        if (product.getDimensions() != null) {
            entity.setLength(product.getDimensions().length());
            entity.setWidth(product.getDimensions().width());
            entity.setHeight(product.getDimensions().height());
            entity.setDimensionUnit(product.getDimensions().unit());
        }

        entity.setStatus(product.getStatus());
        entity.setBrand(product.getBrand());

        entity.setTagsFromSet(product.getTags());

        entity.getImages().clear();
        product.getImages().forEach(img -> {
            ProductImageEntity imgEntity = new ProductImageEntity();
            imgEntity.setProduct(entity);
            imgEntity.setUrl(img.url());
            imgEntity.setAltText(img.altText());
            imgEntity.setPrimary(img.isPrimary());
            imgEntity.setDisplayOrder(img.displayOrder());
            entity.getImages().add(imgEntity);
        });

        entity.getVariants().clear();
        product.getVariants().forEach(variant -> {
            ProductVariantEntity variantEntity = toVariantEntity(variant, entity);
            entity.getVariants().add(variantEntity);
        });

        return entity;
    }

    public Product toDomain(ProductEntity entity) {

        Money basePrice = new Money(
                entity.getBasePrice(),
                Currency.getInstance(entity.getCurrency())
        );

        List<ProductImage> images = entity.getImages().stream()
                .map(img -> new ProductImage(
                        img.getUrl(),
                        img.getAltText(),
                        img.isPrimary(),
                        img.getDisplayOrder()
                ))
                .collect(Collectors.toList());

        List<ProductVariant> variants = entity.getVariants().stream()
                .map(this::toVariantDomain)
                .collect(Collectors.toList());

        Weight weight = null;
        if (entity.getWeightValue() != null && entity.getWeightUnit() != null) {
            weight = new Weight(entity.getWeightValue(), entity.getWeightUnit());
        }

        Dimensions dimensions = null;
        if (entity.getLength() != null && entity.getWidth() != null &&
                entity.getHeight() != null && entity.getDimensionUnit() != null) {
            dimensions = new Dimensions(
                    entity.getLength(),
                    entity.getWidth(),
                    entity.getHeight(),
                    entity.getDimensionUnit()
            );
        }

        return Product.reconstitute(
                entity.getId(),
                entity.getName(),
                entity.getSlug(),
                entity.getDescription(),
                entity.getShortDescription(),
                entity.getVendorId(),
                entity.getCategoryId(),
                basePrice,
                images,
                variants,
                weight,
                dimensions,
                entity.getStatus(),
                entity.getBrand(),
                entity.getTagsAsSet(),
                new HashMap<>()
        );
    }

    private ProductVariantEntity toVariantEntity(ProductVariant variant, ProductEntity product) {
        ProductVariantEntity entity = new ProductVariantEntity();

        entity.setId(variant.getId());
        entity.setProduct(product);
        entity.setSku(variant.getSku().value());
        entity.setPrice(variant.getPrice().amount());
        entity.setCurrency(variant.getPrice().currency().getCurrencyCode());
        entity.setAvailable(variant.isAvailable());
        entity.setStockQuantity(variant.getStockQuantity());

        if (!variant.getAttributes().isEmpty()) {
            try {
                entity.setAttributes(objectMapper.writeValueAsString(variant.getAttributes()));
            } catch (JsonProcessingException e) {
                entity.setAttributes("{}");
            }
        }

        return entity;
    }

    private ProductVariant toVariantDomain(ProductVariantEntity entity) {
        SKU sku = new SKU(entity.getSku());
        Money price = new Money(
                entity.getPrice(),
                Currency.getInstance(entity.getCurrency())
        );

        Map<String, String> attributes = new HashMap<>();
        if (entity.getAttributes() != null && !entity.getAttributes().isBlank()) {
            try {
                attributes = objectMapper.readValue(
                        entity.getAttributes(),
                        new TypeReference<Map<String, String>>() {}
                );
            } catch (JsonProcessingException e) {
            }
        }

        return ProductVariant.reconstitute(
                entity.getId(),
                entity.getProduct().getId(),
                sku,
                price,
                attributes,
                entity.isAvailable(),
                entity.getStockQuantity()
        );
    }
}
