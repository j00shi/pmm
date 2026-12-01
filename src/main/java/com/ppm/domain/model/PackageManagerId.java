package com.ppm.domain.model;

import java.util.Locale;
import java.util.Objects;

/**
 * Value object identifying a package manager (e.g. {@code brew}, {@code apt}).
 *
 * <p>Identifiers are normalised to lower-case so that {@code APT} and
 * {@code apt} are considered equal.</p>
 */
public record PackageManagerId(String value) {

    public PackageManagerId {
        Objects.requireNonNull(value, "package manager id must not be null");
        value = value.trim().toLowerCase(Locale.ROOT);
        if (value.isEmpty()) {
            throw new IllegalArgumentException("package manager id must not be blank");
        }
    }

    public static PackageManagerId of(String value) {
        return new PackageManagerId(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
