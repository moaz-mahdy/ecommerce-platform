package com.ecommerce.modules.product.domain.model;

import com.ecommerce.modules.product.domain.event.ProductCreatedEvent;
import com.ecommerce.modules.product.domain.event.ProductPublishedEvent;
import com.ecommerce.modules.product.domain.event.ProductPriceChangedEvent;
import com.ecommerce.modules.product.domain.valueobject.Dimensions;
import com.ecommerce.modules.product.domain.valueobject.ProductImage;
import com.ecommerce.modules.product.domain.valueobject.Weight;
import com.ecommerce.shared.domain.exception.DomainException;
import com.ecommerce.shared.domain.model.AggregateRoot;
import com.ecommerce.shared.domain.valueobject.Money;
import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Getter
public class Product extends AggregateRoot<String> {

    private String name;
    private String slug;
    private String description;
    private String shortDescription;
    private String vendorId;
    private String categoryId;
    private final Set<String> tags = new HashSet<>();
    private Money basePrice;
    private final List<ProductImage> images = new ArrayList<>();
    private final List<ProductVariant> variants = new ArrayList<>();
    @Setter
    private Weight weight;
    @Setter
    private Dimensions dimensions;
    private ProductStatus status;
    private String brand;
    private Map<String, String> metadata = new HashMap<>();


    protected Product() {
        super();
    }

    public static Product create(
            String name,
            String description,
            String vendorId,
            String categoryId,
            Money basePrice
    ) {
        validateName(name);
        validateVendorId(vendorId);
        validateCategoryId(categoryId);
        validatePrice(basePrice);

        Product product = new Product();
        product.setId(UUID.randomUUID().toString());
        product.name = name.trim();
        product.slug = generateSlug(name);
        product.description = description != null ? description.trim() : "";
        product.shortDescription = generateShortDescription(description);
        product.vendorId = vendorId;
        product.categoryId = categoryId;
        product.basePrice = basePrice;
        product.status = ProductStatus.DRAFT;

        product.registerEvent(new ProductCreatedEvent(
                product.getId(),
                product.name,
                product.vendorId
        ));

        return product;
    }

    public static Product reconstitute(
            String id,
            String name,
            String slug,
            String description,
            String shortDescription,
            String vendorId,
            String categoryId,
            Money basePrice,
            List<ProductImage> images,
            List<ProductVariant> variants,
            Weight weight,
            Dimensions dimensions,
            ProductStatus status,
            String brand,
            Set<String> tags,
            Map<String, String> metadata
    ) {
        Product product = new Product();
        product.setId(id);
        product.name = name;
        product.slug = slug;
        product.description = description;
        product.shortDescription = shortDescription;
        product.vendorId = vendorId;
        product.categoryId = categoryId;
        product.basePrice = basePrice;

        if (images != null) {
            product.images.addAll(images);
        }
        if (variants != null) {
            product.variants.addAll(variants);
        }
        if (tags != null) {
            product.tags.addAll(tags);
        }

        product.weight = weight;
        product.dimensions = dimensions;
        product.status = status;
        product.brand = brand;
        product.metadata = metadata != null ? new HashMap<>(metadata) : new HashMap<>();

        return product;
    }

    public void updateBasicInfo(String newName, String newDescription) {
        validateName(newName);

        this.name = newName.trim();
        this.slug = generateSlug(newName);
        this.description = newDescription != null ? newDescription.trim() : "";
        this.shortDescription = generateShortDescription(newDescription);
    }

    public void updateCategory(String newCategoryId) {
        validateCategoryId(newCategoryId);
        this.categoryId = newCategoryId;
    }

    public void addTag(String tag) {
        if (tag != null && !tag.isBlank()) {
            this.tags.add(tag.trim().toLowerCase());
        }
    }

    public void removeTag(String tag) {
        this.tags.remove(tag);
    }

    public void setBrand(String brand) {
        this.brand = brand != null ? brand.trim() : null;
    }

    public void changeBasePrice(Money newPrice) {
        validatePrice(newPrice);

        Money oldPrice = this.basePrice;
        this.basePrice = newPrice;

        // Domain Event
        registerEvent(new ProductPriceChangedEvent(
                this.getId(),
                oldPrice,
                newPrice
        ));
    }

    public void addImage(ProductImage image) {
        if (image == null) {
            throw new DomainException("Image cannot be null");
        }

        if (image.isPrimary()) {
            images.forEach(img -> {
                if (img.isPrimary()) {
                    images.set(images.indexOf(img), img.markAsSecondary());
                }
            });
        }

        images.add(image);
    }

    public void removeImage(String imageUrl) {
        images.removeIf(img -> img.url().equals(imageUrl));

        if (!images.isEmpty() && images.stream().noneMatch(ProductImage::isPrimary)) {
            ProductImage first = images.get(0);
            images.set(0, first.markAsPrimary());
        }
    }

    public void setPrimaryImage(String imageUrl) {
        boolean found = false;

        for (int i = 0; i < images.size(); i++) {
            ProductImage img = images.get(i);

            if (img.url().equals(imageUrl)) {
                images.set(i, img.markAsPrimary());
                found = true;
            } else if (img.isPrimary()) {
                images.set(i, img.markAsSecondary());
            }
        }

        if (!found) {
            throw new DomainException("Image not found: " + imageUrl);
        }
    }

    public Optional<ProductImage> getPrimaryImage() {
        return images.stream()
                .filter(ProductImage::isPrimary)
                .findFirst();
    }

    public List<ProductImage> getImages() {
        return List.copyOf(images);
    }

    public void addVariant(ProductVariant variant) {
        if (variant == null) {
            throw new DomainException("Variant cannot be null");
        }

        if (variants.stream().anyMatch(v -> v.getSku().equals(variant.getSku()))) {
            throw new DomainException("Variant with SKU already exists: " + variant.getSku());
        }

        variants.add(variant);
    }

    public void removeVariant(String variantId) {
        if (variants.size() == 1) {
            throw new DomainException("Cannot remove last variant. Product must have at least one variant.");
        }

        variants.removeIf(v -> v.getId().equals(variantId));
    }

    public Optional<ProductVariant> getVariant(String variantId) {
        return variants.stream()
                .filter(v -> v.getId().equals(variantId))
                .findFirst();
    }

    public Optional<ProductVariant> getVariantBySku(String sku) {
        return variants.stream()
                .filter(v -> v.getSku().value().equals(sku))
                .findFirst();
    }

    public List<ProductVariant> getVariants() {
        return List.copyOf(variants);
    }

    public void publish() {
        if (!status.canBePublished()) {
            throw new DomainException(
                    "Product cannot be published in status: " + status
            );
        }

        if (images.isEmpty()) {
            throw new DomainException("Product must have at least one image before publishing");
        }
        if (variants.isEmpty()) {
            throw new DomainException("Product must have at least one variant before publishing");
        }

        this.status = ProductStatus.PUBLISHED;

        registerEvent(new ProductPublishedEvent(
                this.getId(),
                this.name,
                this.vendorId
        ));
    }

    public void archive() {
        if (status == ProductStatus.DRAFT) {
            throw new DomainException("Cannot archive draft product. Delete it instead.");
        }

        this.status = ProductStatus.ARCHIVED;
    }

    public void markAsOutOfStock() {
        this.status = ProductStatus.OUT_OF_STOCK;
    }

    public void republish() {
        if (status == ProductStatus.DRAFT) {
            throw new DomainException("Use publish() for draft products");
        }

        this.status = ProductStatus.PUBLISHED;
    }

    public boolean isPublished() {
        return status == ProductStatus.PUBLISHED;
    }

    public boolean isDraft() {
        return status == ProductStatus.DRAFT;
    }

    public boolean isArchived() {
        return status == ProductStatus.ARCHIVED;
    }

    public boolean isAvailableForPurchase() {
        return status.isAvailableForPurchase() &&
                variants.stream().anyMatch(ProductVariant::isAvailableForPurchase);
    }

    public boolean belongsToVendor(String vendorId) {
        return this.vendorId.equals(vendorId);
    }

    public Set<String> getTags() {
        return Set.copyOf(tags);
    }

    public Map<String, String> getMetadata() {
        return Map.copyOf(metadata);
    }

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new DomainException("Product name is required");
        }
        if (name.length() > 200) {
            throw new DomainException("Product name too long (max 200 characters)");
        }
    }

    private static void validateVendorId(String vendorId) {
        if (vendorId == null || vendorId.isBlank()) {
            throw new DomainException("Vendor ID is required");
        }
    }

    private static void validateCategoryId(String categoryId) {
        if (categoryId == null || categoryId.isBlank()) {
            throw new DomainException("Category ID is required");
        }
    }

    private static void validatePrice(Money price) {
        if (price == null) {
            throw new DomainException("Price is required");
        }
        if (!price.isPositive()) {
            throw new DomainException("Price must be positive");
        }
    }

    private static String generateSlug(String name) {
        return name.toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
    }

    private static String generateShortDescription(String description) {
        if (description == null || description.isBlank()) {
            return "";
        }

        String cleaned = description.trim();
        if (cleaned.length() <= 150) {
            return cleaned;
        }

        return cleaned.substring(0, 147) + "...";
    }
}
