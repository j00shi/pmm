package com.ppm.cli;

import com.ppm.cli.support.PmmServices;
import com.ppm.cli.support.TablePrinter;
import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageManagerId;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;

/**
 * {@code pmm list} — list installed packages across all detected managers, or a
 * single manager when {@code --manager} is given.
 */
@Command(
        name = "list",
        description = "List installed packages across one or more package managers.",
        mixinStandardHelpOptions = true)
public final class ListCommand implements Callable<Integer> {

    @Option(names = {"-m", "--manager"},
            description = "Only list packages from this manager (e.g. brew, apt).")
    private String manager;

    @Override
    public Integer call() {
        PmmServices services = PmmServices.createDefault();
        Optional<PackageManagerId> filter = (manager == null || manager.isBlank())
                ? Optional.empty()
                : Optional.of(PackageManagerId.of(manager));

        List<InstalledPackage> packages;
        try {
            packages = services.queryService().installedPackages(filter);
        } catch (IllegalArgumentException e) {
            System.err.println("error: " + e.getMessage());
            return 2;
        }

        if (packages.isEmpty()) {
            System.out.println("No installed packages found.");
            return 0;
        }

        List<List<String>> rows = new ArrayList<>();
        for (InstalledPackage pkg : packages) {
            rows.add(List.of(pkg.manager().value(), pkg.name().value(), pkg.version().value()));
        }
        TablePrinter.print(System.out, List.of("MANAGER", "PACKAGE", "VERSION"), rows);
        System.out.printf("%n%d package(s).%n", packages.size());
        return 0;
    }
}
