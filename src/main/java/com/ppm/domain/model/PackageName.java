package com.ppm.domain.model;

import java.util.Objects;

/**
 * Value object for a package name within a single package manager's namespace.
 *
 * <p>Package names are case-sensitive on some managers, so the value is only
 * trimmed, never case-folded.</p>
 */
public record PackageName(String value) {

    public PackageName {
        Objects.requireNonNull(value, "package name must not be null");
        value = value.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("package name must not be blank");
        }
    }

    public static PackageName of(String value) {
        return new PackageName(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
