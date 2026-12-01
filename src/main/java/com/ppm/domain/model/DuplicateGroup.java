package com.ppm.domain.model;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Value object describing one piece of software found installed under more than
 * one package manager (e.g. {@code python} via both apt and brew).
 */
public record DuplicateGroup(PackageName name, List<InstalledPackage> occurrences) {

    public DuplicateGroup {
        Objects.requireNonNull(name, "name must not be null");
        occurrences = List.copyOf(Objects.requireNonNull(occurrences, "occurrences must not be null"));
        if (occurrences.size() < 2) {
            throw new IllegalArgumentException("a duplicate group needs at least two occurrences");
        }
    }

    /** The distinct managers this software is installed through. */
    public List<PackageManagerId> managers() {
        return occurrences.stream()
                .map(InstalledPackage::manager)
                .distinct()
                .collect(Collectors.toList());
    }
}
