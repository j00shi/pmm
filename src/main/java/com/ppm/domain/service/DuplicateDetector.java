package com.ppm.domain.service;

import com.ppm.domain.model.DuplicateGroup;
import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageManagerId;
import com.ppm.domain.model.PackageName;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Domain service that detects the same software installed through more than one
 * package manager.
 *
 * <p>Two installations are treated as "the same software" when their package
 * names match case-insensitively. Cross-manager <em>name</em> differences
 * (e.g. {@code python3} vs {@code python}) are the concern of name mapping /
 * migration, not of this detector.</p>
 */
public final class DuplicateDetector {

    public List<DuplicateGroup> detect(Iterable<InstalledPackage> packages) {
        Map<String, List<InstalledPackage>> byName = new LinkedHashMap<>();
        for (InstalledPackage pkg : packages) {
            String key = pkg.name().value().toLowerCase(Locale.ROOT);
            byName.computeIfAbsent(key, k -> new ArrayList<>()).add(pkg);
        }

        List<DuplicateGroup> groups = new ArrayList<>();
        for (List<InstalledPackage> occurrences : byName.values()) {
            if (distinctManagerCount(occurrences) >= 2) {
                PackageName name = occurrences.get(0).name();
                groups.add(new DuplicateGroup(name, occurrences));
            }
        }
        return groups;
    }

    private static long distinctManagerCount(List<InstalledPackage> occurrences) {
        return occurrences.stream()
                .map(InstalledPackage::manager)
                .map(PackageManagerId::value)
                .distinct()
                .count();
    }
}
