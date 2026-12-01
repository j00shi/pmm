package com.ppm.domain.model;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Value object: a plan for migrating a set of packages onto a target package
 * manager. Each {@link MigrationItem} records how one source package resolved.
 */
public record MigrationPlan(PackageManagerId targetManager, List<MigrationItem> items) {

    public MigrationPlan {
        Objects.requireNonNull(targetManager, "targetManager must not be null");
        items = List.copyOf(Objects.requireNonNull(items, "items must not be null"));
    }

    public List<MigrationItem> withStatus(MigrationStatus status) {
        return items.stream()
                .filter(item -> item.status() == status)
                .collect(Collectors.toList());
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
