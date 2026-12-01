package com.ppm.domain.model;

import java.util.Objects;

/**
 * Value object describing a version change for a single package coordinate
 * between two snapshots.
 */
public record VersionChange(PackageCoordinate coordinate,
                            PackageVersion source,
                            PackageVersion target) {

    public VersionChange {
        Objects.requireNonNull(coordinate, "coordinate must not be null");
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(target, "target must not be null");
    }

    @Override
    public String toString() {
        return coordinate + ": " + source + " -> " + target;
    }
}
