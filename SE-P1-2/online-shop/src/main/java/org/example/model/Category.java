package org.example.model;

import java.util.Objects;

public class Category {

    private final long id;
    private final String name;
    private final boolean active;

    public Category(long id, String name, boolean active) {
        this.id = id;
        this.name = Validation.requireNonBlank(name, "Category name");
        this.active = active;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Category category && id == category.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
