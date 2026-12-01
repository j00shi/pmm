package com.ppm.application;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageManagerId;
import com.ppm.infrastructure.pm.PackageManagerAdapter;
import com.ppm.infrastructure.pm.PackageManagerRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Application service for querying packages currently installed on the system.
 * Orchestrates the adapters behind the {@link PackageManagerRegistry} without
 * exposing infrastructure details to the CLI.
 */
public final class PackageQueryService {

    private final PackageManagerRegistry registry;

    public PackageQueryService(PackageManagerRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
    }

    /**
     * List installed packages.
     *
     * @param managerFilter if present, query only that manager; otherwise query
     *                      every manager detected on this system
     * @throws IllegalArgumentException if the requested manager is unknown
     */
    public List<InstalledPackage> installedPackages(Optional<PackageManagerId> managerFilter) {
        List<InstalledPackage> result = new ArrayList<>();
        for (PackageManagerAdapter adapter : resolveTargets(managerFilter)) {
            result.addAll(adapter.listInstalled());
        }
        return result;
    }

    /** Adapters whose executable is present on this system. */
    public List<PackageManagerAdapter> availableManagers() {
        return registry.available();
    }

    private List<PackageManagerAdapter> resolveTargets(Optional<PackageManagerId> managerFilter) {
        if (managerFilter.isEmpty()) {
            return registry.available();
        }
        PackageManagerId id = managerFilter.get();
        PackageManagerAdapter adapter = registry.find(id)
                .orElseThrow(() -> new IllegalArgumentException("Unknown package manager: " + id));
        return List.of(adapter);
    }
}
