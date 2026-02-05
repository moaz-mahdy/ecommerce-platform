package com.ecommerce.modules.product.infrastructure.persistence.entity;

import com.ecommerce.shared.infrastructure.persistence.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "product_variants", schema = "product_schema")
@Getter
@Setter
public class ProductVariantEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;

    @Column(name = "sku", nullable = false, unique = true, length = 50)
    private String sku;

    @Column(name = "price", nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "attributes", columnDefinition = "TEXT")
    private String attributes;

    @Column(name = "available", nullable = false)
    private boolean available;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;
}
