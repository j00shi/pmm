package com.ppm.domain.model;

import java.util.Objects;

/**
 * Value object locating a package within a specific package manager's
 * namespace: the pair ({@link PackageManagerId}, {@link PackageName}).
 *
 * <p>This is the "introduce parameter object" result that replaces passing a
 * manager id and a name around as two separate primitives.</p>
 */
public record PackageCoordinate(PackageManagerId manager, PackageName name) {

    public PackageCoordinate {
        Objects.requireNonNull(manager, "manager must not be null");
        Objects.requireNonNull(name, "name must not be null");
    }

    public static PackageCoordinate of(PackageManagerId manager, PackageName name) {
        return new PackageCoordinate(manager, name);
    }

    public static PackageCoordinate of(String manager, String name) {
        return new PackageCoordinate(PackageManagerId.of(manager), PackageName.of(name));
    }

    @Override
    public String toString() {
        return manager + ":" + name;
    }
}
