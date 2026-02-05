package com.ecommerce.shared.domain.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@EqualsAndHashCode(of = "id")
@NoArgsConstructor
public abstract class Entity<ID> {

    protected ID id;

    protected Entity(ID id) {
        this.id = id;
    }

    public boolean isPersisted() {
        return id != null;
    }

    protected void setId(ID id) {
        this.id = id;
    }
}
