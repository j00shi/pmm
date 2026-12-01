package com.ppm.domain.model;

import java.util.Objects;

/**
 * Value object describing a package installed on the system: its
 * {@link PackageCoordinate} together with the installed {@link PackageVersion}.
 */
public record InstalledPackage(PackageCoordinate coordinate, PackageVersion version) {

    public InstalledPackage {
        Objects.requireNonNull(coordinate, "coordinate must not be null");
        Objects.requireNonNull(version, "version must not be null");
    }

    public static InstalledPackage of(PackageCoordinate coordinate, PackageVersion version) {
        return new InstalledPackage(coordinate, version);
    }

    public static InstalledPackage of(String manager, String name, String version) {
        return new InstalledPackage(PackageCoordinate.of(manager, name), PackageVersion.of(version));
    }

    /** Convenience accessor for the owning package manager. */
    public PackageManagerId manager() {
        return coordinate.manager();
    }

    /** Convenience accessor for the package name. */
    public PackageName name() {
        return coordinate.name();
    }

    @Override
    public String toString() {
        return coordinate + "@" + version;
    }
}
