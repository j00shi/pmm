package com.ppm.application;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.MigrationItem;
import com.ppm.domain.model.MigrationPlan;
import com.ppm.domain.model.SearchHit;
import com.ppm.domain.model.Snapshot;
import com.ppm.domain.service.NameMapper;
import com.ppm.infrastructure.pm.PackageManagerAdapter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Application service that builds a {@link MigrationPlan}: for every package in
 * a source snapshot that is not already installed on the current system, it
 * asks the target manager what it offers and delegates name resolution to the
 * {@link NameMapper}.
 */
public final class MigrationService {

    private final PackageQueryService queryService;
    private final NameMapper nameMapper;

    public MigrationService(PackageQueryService queryService, NameMapper nameMapper) {
        this.queryService = Objects.requireNonNull(queryService, "queryService must not be null");
        this.nameMapper = Objects.requireNonNull(nameMapper, "nameMapper must not be null");
    }

    public MigrationPlan plan(Snapshot source, PackageManagerAdapter target) {
        Set<String> alreadyInstalled = currentInstalledNames();

        List<MigrationItem> items = new ArrayList<>();
        for (InstalledPackage pkg : source.packages()) {
            if (alreadyInstalled.contains(normalise(pkg.name().value()))) {
                continue; // already present on this system
            }
            List<SearchHit> candidates = target.search(pkg.name().value());
            items.add(nameMapper.map(pkg, candidates));
        }
        return new MigrationPlan(target.id(), items);
    }

    private Set<String> currentInstalledNames() {
        Set<String> names = new HashSet<>();
        for (InstalledPackage pkg : queryService.installedPackages(Optional.empty())) {
            names.add(normalise(pkg.name().value()));
        }
        return names;
    }

    private static String normalise(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
