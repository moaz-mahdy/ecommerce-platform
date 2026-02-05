package com.ecommerce.modules.product.domain.model;

import com.ecommerce.shared.domain.exception.DomainException;
import com.ecommerce.shared.domain.model.Entity;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


@Getter
public class Category extends Entity<String> {

    private String name;
    private String slug;
    private String description;
    private String parentCategoryId;
    private final List<String> childCategoryIds = new ArrayList<>();
    private int displayOrder;
    private boolean active;

    protected Category() {
        super();
    }

    public static Category createRoot(String name, String description) {
        validateName(name);

        Category category = new Category();
        category.name = name.trim();
        category.slug = generateSlug(name);
        category.description = description != null ? description.trim() : "";
        category.parentCategoryId = null;
        category.active = true;
        category.displayOrder = 0;

        return category;
    }

    public static Category createSubcategory(
            String name,
            String description,
            String parentCategoryId
    ) {
        validateName(name);

        if (parentCategoryId == null || parentCategoryId.isBlank()) {
            throw new DomainException("Parent category required for subcategory");
        }

        Category category = new Category();
        category.name = name.trim();
        category.slug = generateSlug(name);
        category.description = description != null ? description.trim() : "";
        category.parentCategoryId = parentCategoryId;
        category.active = true;
        category.displayOrder = 0;

        return category;
    }

    public static Category reconstitute(
            String id,
            String name,
            String slug,
            String description,
            String parentCategoryId,
            List<String> childCategoryIds,
            int displayOrder,
            boolean active
    ) {
        Category category = new Category();
        category.setId(id);
        category.name = name;
        category.slug = slug;
        category.description = description;
        category.parentCategoryId = parentCategoryId;
        if (childCategoryIds != null) {
            category.childCategoryIds.addAll(childCategoryIds);
        }
        category.displayOrder = displayOrder;
        category.active = active;

        return category;
    }

    public void updateInfo(String newName, String newDescription) {
        validateName(newName);

        this.name = newName.trim();
        this.slug = generateSlug(newName);
        this.description = newDescription != null ? newDescription.trim() : "";
    }

    public void addChild(String childCategoryId) {
        if (childCategoryId == null || childCategoryId.isBlank()) {
            throw new DomainException("Child category ID cannot be empty");
        }

        if (!childCategoryIds.contains(childCategoryId)) {
            childCategoryIds.add(childCategoryId);
        }
    }

    public void removeChild(String childCategoryId) {
        childCategoryIds.remove(childCategoryId);
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        if (hasChildren()) {
            throw new DomainException(
                    "Cannot deactivate category with subcategories"
            );
        }
        this.active = false;
    }

    public void changeDisplayOrder(int newOrder) {
        if (newOrder < 0) {
            throw new DomainException("Display order cannot be negative");
        }
        this.displayOrder = newOrder;
    }

    public boolean isRoot() {
        return parentCategoryId == null;
    }

    public boolean hasChildren() {
        return !childCategoryIds.isEmpty();
    }

    public List<String> getChildCategoryIds() {
        return Collections.unmodifiableList(childCategoryIds);
    }

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new DomainException("Category name is required");
        }
        if (name.length() > 100) {
            throw new DomainException("Category name too long (max 100)");
        }
    }

    private static String generateSlug(String name) {
        return name.toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
    }
}
