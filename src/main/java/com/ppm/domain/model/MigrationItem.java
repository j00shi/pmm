package com.ppm.domain.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Value object describing how one source package maps onto the target package
 * manager: its resolution status, the chosen target name (when resolved) and
 * the candidate names the target offered (for the user to verify).
 */
public record MigrationItem(InstalledPackage source,
                            MigrationStatus status,
                            PackageName target,
                            List<PackageName> candidates) {

    public MigrationItem {
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(status, "status must not be null");
        candidates = List.copyOf(Objects.requireNonNull(candidates, "candidates must not be null"));
    }

    public static MigrationItem resolved(InstalledPackage source, PackageName target) {
        return new MigrationItem(source, MigrationStatus.RESOLVED,
                Objects.requireNonNull(target), List.of(target));
    }

    public static MigrationItem ambiguous(InstalledPackage source, List<PackageName> candidates) {
        return new MigrationItem(source, MigrationStatus.AMBIGUOUS, null, candidates);
    }

    public static MigrationItem unresolved(InstalledPackage source) {
        return new MigrationItem(source, MigrationStatus.UNRESOLVED, null, List.of());
    }

    /** The resolved target name, if any. */
    public Optional<PackageName> targetName() {
        return Optional.ofNullable(target);
    }
}
