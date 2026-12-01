package com.ppm.domain.model;

import java.util.List;
import java.util.Objects;

/**
 * Value object holding the result of comparing a <em>source</em> set of
 * packages against a <em>target</em> set.
 *
 * <ul>
 *   <li>{@link #missing()} — present in source, absent from target
 *       (i.e. what you would need to install to reach the source state)</li>
 *   <li>{@link #added()} — present in target, absent from source</li>
 *   <li>{@link #changed()} — present in both but at a different version</li>
 * </ul>
 */
public record DiffResult(List<InstalledPackage> missing,
                         List<InstalledPackage> added,
                         List<VersionChange> changed) {

    public DiffResult {
        missing = List.copyOf(Objects.requireNonNull(missing, "missing"));
        added = List.copyOf(Objects.requireNonNull(added, "added"));
        changed = List.copyOf(Objects.requireNonNull(changed, "changed"));
    }

    public boolean isIdentical() {
        return missing.isEmpty() && added.isEmpty() && changed.isEmpty();
    }
}
