package com.ecommerce.modules.product.infrastructure.persistence.entity;

import com.ecommerce.modules.product.domain.model.ProductStatus;
import com.ecommerce.shared.infrastructure.persistence.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Entity
@Table(name = "products", schema = "product_schema")
@Getter
@Setter
public class ProductEntity extends BaseEntity {

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "slug", nullable = false, unique = true, length = 250)
    private String slug;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "short_description", length = 500)
    private String shortDescription;

    @Column(name = "vendor_id", nullable = false, length = 36)
    private String vendorId;

    @Column(name = "category_id", nullable = false, length = 36)
    private String categoryId;

    @Column(name = "base_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal basePrice;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "weight_value", precision = 10, scale = 2)
    private BigDecimal weightValue;

    @Column(name = "weight_unit", length = 10)
    private String weightUnit;

    @Column(name = "length", precision = 10, scale = 2)
    private BigDecimal length;

    @Column(name = "width", precision = 10, scale = 2)
    private BigDecimal width;

    @Column(name = "height", precision = 10, scale = 2)
    private BigDecimal height;

    @Column(name = "dimension_unit", length = 10)
    private String dimensionUnit;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ProductStatus status;

    @Column(name = "brand", length = 100)
    private String brand;

    @Column(name = "tags", length = 500)
    private String tags;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductImageEntity> images = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductVariantEntity> variants = new ArrayList<>();

    public Set<String> getTagsAsSet() {
        Set<String> tagSet = new HashSet<>();
        if (tags != null && !tags.isBlank()) {
            String[] tagArray = tags.split(",");
            for (String tag : tagArray) {
                tagSet.add(tag.trim());
            }
        }
        return tagSet;
    }

    public void setTagsFromSet(Set<String> tagSet) {
        if (tagSet == null || tagSet.isEmpty()) {
            this.tags = "";
        } else {
            this.tags = String.join(",", tagSet);
        }
    }
}
