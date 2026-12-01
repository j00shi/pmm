package com.ppm.infrastructure.pm;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageManagerId;
import com.ppm.domain.model.PackageName;
import com.ppm.domain.model.SearchHit;

import java.util.List;

/**
 * Strategy/Adapter abstraction over a single package manager. Each supported
 * manager (brew, apt, dnf, ...) provides one implementation that knows how to
 * invoke that manager's CLI and parse its output into domain
 * {@link InstalledPackage} value objects.
 *
 * <p>This interface is the "after" of the design-pattern refactoring: instead
 * of a central {@code switch} over a manager type, behaviour is selected
 * polymorphically through the concrete adapter chosen by the
 * {@link PackageManagerRegistry}.</p>
 */
public interface PackageManagerAdapter {

    /** Stable identifier used in snapshots and on the command line. */
    PackageManagerId id();

    /** Human-readable name shown in CLI output. */
    String displayName();

    /** @return {@code true} if this manager's executable is present on this system. */
    boolean isAvailable();

    /** @return all packages this manager reports as installed. */
    List<InstalledPackage> listInstalled();

    /**
     * Search this manager's catalogue for packages matching the query.
     *
     * @return matching packages this manager offers (may be empty)
     */
    List<SearchHit> search(String query);

    /**
     * Install a package by name using this manager.
     *
     * @return {@code true} if the manager reported success (exit code 0)
     */
    boolean install(PackageName name);
}
