package com.ppm.infrastructure.pm;

import com.ppm.domain.model.PackageManagerId;
import com.ppm.infrastructure.pm.adapter.AptAdapter;
import com.ppm.infrastructure.pm.adapter.DnfAdapter;
import com.ppm.infrastructure.pm.adapter.FlatpakAdapter;
import com.ppm.infrastructure.pm.adapter.HomebrewAdapter;
import com.ppm.infrastructure.pm.adapter.PacmanAdapter;
import com.ppm.infrastructure.pm.adapter.SnapAdapter;
import com.ppm.infrastructure.pm.adapter.WingetAdapter;
import com.ppm.infrastructure.process.ProcessExecutor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Registry and factory for {@link PackageManagerAdapter}s. Holds every adapter
 * PMM knows about and answers two questions the application layer needs: which
 * managers exist on this machine, and which adapter backs a given id.
 */
public final class PackageManagerRegistry {

    private final Map<PackageManagerId, PackageManagerAdapter> adapters = new LinkedHashMap<>();

    public PackageManagerRegistry(Collection<PackageManagerAdapter> adapters) {
        Objects.requireNonNull(adapters, "adapters must not be null");
        for (PackageManagerAdapter adapter : adapters) {
            this.adapters.put(adapter.id(), adapter);
        }
    }

    /** The built-in adapters PMM ships, all sharing one executor. */
    public static List<PackageManagerAdapter> builtinAdapters(ProcessExecutor executor) {
        Objects.requireNonNull(executor, "executor must not be null");
        return List.of(
                new HomebrewAdapter(executor),
                new AptAdapter(executor),
                new DnfAdapter(executor),
                new PacmanAdapter(executor),
                new WingetAdapter(executor),
                new FlatpakAdapter(executor),
                new SnapAdapter(executor));
    }

    /** Registry populated with every built-in adapter, all sharing one executor. */
    public static PackageManagerRegistry withDefaults(ProcessExecutor executor) {
        return new PackageManagerRegistry(builtinAdapters(executor));
    }

    /** @return every adapter PMM supports, regardless of availability. */
    public List<PackageManagerAdapter> all() {
        return new ArrayList<>(adapters.values());
    }

    /** @return only the adapters whose executable is present on this system. */
    public List<PackageManagerAdapter> available() {
        List<PackageManagerAdapter> result = new ArrayList<>();
        for (PackageManagerAdapter adapter : adapters.values()) {
            if (adapter.isAvailable()) {
                result.add(adapter);
            }
        }
        return result;
    }

    public Optional<PackageManagerAdapter> find(PackageManagerId id) {
        return Optional.ofNullable(adapters.get(id));
    }

    public Optional<PackageManagerAdapter> find(String id) {
        return find(PackageManagerId.of(id));
    }
}
