package com.ppm.cli;

import com.ppm.cli.support.PmmServices;
import com.ppm.domain.model.DuplicateGroup;
import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageManagerId;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

import picocli.CommandLine.Command;

/**
 * {@code pmm dedupe} — find software installed through more than one package
 * manager, so redundant installs can be cleaned up.
 */
@Command(
        name = "dedupe",
        description = "Detect software installed via multiple package managers.",
        mixinStandardHelpOptions = true)
public final class DedupeCommand implements Callable<Integer> {

    @Override
    public Integer call() {
        PmmServices services = PmmServices.createDefault();
        List<InstalledPackage> installed = services.queryService().installedPackages(Optional.empty());
        List<DuplicateGroup> groups = services.duplicateDetector().detect(installed);

        if (groups.isEmpty()) {
            System.out.println("No cross-manager duplicates found.");
            return 0;
        }

        for (DuplicateGroup group : groups) {
            String managers = group.managers().stream()
                    .map(PackageManagerId::value)
                    .collect(Collectors.joining(", "));
            System.out.printf("%s  (via %s)%n", group.name().value(), managers);
            for (InstalledPackage occurrence : group.occurrences()) {
                System.out.printf("  - %s %s%n",
                        occurrence.manager().value(), occurrence.version().value());
            }
        }
        System.out.printf("%n%d duplicate group(s).%n", groups.size());
        return 0;
    }
}
