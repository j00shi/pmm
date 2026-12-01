package com.ppm.domain.model;

import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Aggregate root representing a captured set of installed packages at a point
 * in time.
 *
 * <p>A snapshot has identity (its {@link #name()}) and a lifecycle, which makes
 * it an entity rather than a value object. It owns its {@link InstalledPackage}
 * entries: callers mutate the set only through {@link #addPackage} /
 * {@link #addPackages}, never by reaching into the returned (unmodifiable)
 * collection. Two snapshots are equal when they share a name.</p>
 */
public final class Snapshot {

    private final String name;
    private final Instant createdAt;
    private final String osName;
    private final Set<InstalledPackage> packages = new LinkedHashSet<>();

    public Snapshot(String name, Instant createdAt, String osName) {
        this.name = requireName(name);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.osName = osName == null ? "unknown" : osName;
    }

    /** Factory for a fresh snapshot stamped with the current time and OS. */
    public static Snapshot create(String name) {
        return new Snapshot(name, Instant.now(), System.getProperty("os.name", "unknown"));
    }

    private static String requireName(String name) {
        Objects.requireNonNull(name, "snapshot name must not be null");
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("snapshot name must not be blank");
        }
        return trimmed;
    }

    public void addPackage(InstalledPackage pkg) {
        packages.add(Objects.requireNonNull(pkg, "package must not be null"));
    }

    public void addPackages(Collection<InstalledPackage> toAdd) {
        Objects.requireNonNull(toAdd, "packages must not be null");
        toAdd.forEach(this::addPackage);
    }

    public String name() {
        return name;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public String osName() {
        return osName;
    }

    /** @return an unmodifiable view of the packages owned by this snapshot. */
    public Set<InstalledPackage> packages() {
        return Collections.unmodifiableSet(packages);
    }

    /** @return the packages belonging to a single package manager. */
    public List<InstalledPackage> packagesFor(PackageManagerId manager) {
        Objects.requireNonNull(manager, "manager must not be null");
        return packages.stream()
                .filter(p -> p.manager().equals(manager))
                .collect(Collectors.toList());
    }

    public int size() {
        return packages.size();
    }

    public boolean isEmpty() {
        return packages.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Snapshot other)) {
            return false;
        }
        return name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return "Snapshot{name=" + name + ", packages=" + packages.size() + "}";
    }
}
