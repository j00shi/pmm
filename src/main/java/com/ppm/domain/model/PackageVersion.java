package com.ppm.domain.model;

import java.util.Objects;

/**
 * Value object for a package version string.
 *
 * <p>Versions across package managers do not share a common grammar, so the
 * value is treated as an opaque string. When a manager does not report a
 * version, {@link #UNKNOWN} is used instead of {@code null}.</p>
 */
public record PackageVersion(String value) {

    private static final String UNKNOWN_VALUE = "unknown";

    /** Shared instance used when a manager reports no version. */
    public static final PackageVersion UNKNOWN = new PackageVersion(UNKNOWN_VALUE);

    public PackageVersion {
        Objects.requireNonNull(value, "version must not be null");
        value = value.trim();
        if (value.isEmpty()) {
            value = UNKNOWN_VALUE;
        }
    }

    public static PackageVersion of(String value) {
        return new PackageVersion(value);
    }

    /** @return {@code true} if a concrete version is known. */
    public boolean isKnown() {
        return !value.equals(UNKNOWN_VALUE);
    }

    @Override
    public String toString() {
        return value;
    }
}
