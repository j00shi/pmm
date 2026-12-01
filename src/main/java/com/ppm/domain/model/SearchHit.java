package com.ppm.domain.model;

import java.util.Objects;

/**
 * Value object for a single search result: a package coordinate a manager
 * offers for a query, plus an optional short description.
 */
public record SearchHit(PackageCoordinate coordinate, String description) {

    public SearchHit {
        Objects.requireNonNull(coordinate, "coordinate must not be null");
        description = description == null ? "" : description.strip();
    }

    public static SearchHit of(String manager, String name, String description) {
        return new SearchHit(PackageCoordinate.of(manager, name), description);
    }

    public PackageManagerId manager() {
        return coordinate.manager();
    }

    public PackageName name() {
        return coordinate.name();
    }
}
