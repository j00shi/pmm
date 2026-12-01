package com.ppm.cli;

import com.ppm.application.SnapshotNotFoundException;
import com.ppm.cli.support.PmmServices;
import com.ppm.domain.model.DiffResult;
import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.Snapshot;
import com.ppm.domain.model.VersionChange;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.util.List;
import java.util.concurrent.Callable;

/**
 * {@code pmm diff <source> [target]} — compare a snapshot against another
 * snapshot, or (when target is omitted) against the current system.
 */
@Command(
        name = "diff",
        description = "Compare installed packages between two snapshots, "
                + "or a snapshot and the current system.",
        mixinStandardHelpOptions = true)
public final class DiffCommand implements Callable<Integer> {

    @Parameters(index = "0", paramLabel = "<source>",
            description = "Source snapshot name.")
    private String source;

    @Parameters(index = "1", arity = "0..1", paramLabel = "[target]",
            description = "Target snapshot name (default: the current system).")
    private String target;

    @Override
    public Integer call() {
        PmmServices services = PmmServices.createDefault();
        Snapshot sourceSnapshot;
        Snapshot targetSnapshot;
        String targetLabel;
        try {
            sourceSnapshot = services.snapshotService().require(source);
            if (target != null && !target.isBlank()) {
                targetSnapshot = services.snapshotService().require(target);
                targetLabel = target;
            } else {
                targetSnapshot = services.snapshotService().currentSystem();
                targetLabel = "current system";
            }
        } catch (SnapshotNotFoundException e) {
            System.err.println("error: " + e.getMessage());
            return 2;
        }

        DiffResult result = services.diffService().diff(sourceSnapshot, targetSnapshot);
        if (result.isIdentical()) {
            System.out.printf("'%s' and %s are identical.%n", source, targetLabel);
            return 0;
        }

        printPackages(String.format("Missing in %s (present in '%s'):", targetLabel, source),
                result.missing());
        printPackages(String.format("Only in %s:", targetLabel), result.added());
        printChanges(result.changed());

        System.out.printf("%n%d missing, %d added, %d changed.%n",
                result.missing().size(), result.added().size(), result.changed().size());
        return 0;
    }

    private static void printPackages(String header, List<InstalledPackage> packages) {
        if (packages.isEmpty()) {
            return;
        }
        System.out.println(header);
        for (InstalledPackage pkg : packages) {
            System.out.printf("  %s %s (%s)%n",
                    pkg.manager().value(), pkg.name().value(), pkg.version().value());
        }
        System.out.println();
    }

    private static void printChanges(List<VersionChange> changes) {
        if (changes.isEmpty()) {
            return;
        }
        System.out.println("Version changes:");
        for (VersionChange change : changes) {
            System.out.printf("  %s: %s -> %s%n",
                    change.coordinate(), change.source(), change.target());
        }
        System.out.println();
    }
}
