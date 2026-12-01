package com.ppm.cli;

import com.ppm.application.SnapshotNotFoundException;
import com.ppm.cli.support.PmmServices;
import com.ppm.domain.model.MigrationItem;
import com.ppm.domain.model.MigrationPlan;
import com.ppm.domain.model.MigrationStatus;
import com.ppm.domain.model.PackageName;
import com.ppm.domain.model.Snapshot;
import com.ppm.infrastructure.pm.PackageManagerAdapter;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

/**
 * {@code pmm sync --from <snapshot>} — install packages from a snapshot onto the
 * current system via a target manager, resolving names against what the target
 * actually offers. Defaults to a preview; {@code --dry-run} forces preview-only.
 */
@Command(
        name = "sync",
        description = "Install missing packages from a snapshot via a target package manager.",
        mixinStandardHelpOptions = true)
public final class SyncCommand implements Callable<Integer> {

    @Option(names = {"-f", "--from"}, required = true, paramLabel = "<snapshot>",
            description = "Source snapshot to migrate from.")
    private String from;

    @Option(names = {"-t", "--to"}, paramLabel = "<manager>",
            description = "Target manager to install with (default: first available).")
    private String to;

    @Option(names = "--dry-run", description = "Only preview; do not install anything.")
    private boolean dryRun;

    @Option(names = {"-y", "--yes"}, description = "Do not prompt for confirmation before installing.")
    private boolean assumeYes;

    @Override
    public Integer call() {
        PmmServices services = PmmServices.createDefault();

        Snapshot source;
        try {
            source = services.snapshotService().require(from);
        } catch (SnapshotNotFoundException e) {
            System.err.println("error: " + e.getMessage());
            return 2;
        }

        Optional<PackageManagerAdapter> target = resolveTarget(services);
        if (target.isEmpty()) {
            System.err.println("error: no suitable target package manager is available.");
            return 2;
        }
        PackageManagerAdapter targetAdapter = target.get();

        MigrationPlan plan = services.migrationService().plan(source, targetAdapter);
        printPlan(plan, targetAdapter);

        List<MigrationItem> resolved = plan.withStatus(MigrationStatus.RESOLVED);
        if (dryRun || resolved.isEmpty()) {
            return 0;
        }
        if (!assumeYes && !confirm(resolved.size(), targetAdapter.displayName())) {
            System.out.println("Aborted.");
            return 0;
        }
        return install(resolved, targetAdapter);
    }

    private Optional<PackageManagerAdapter> resolveTarget(PmmServices services) {
        if (to != null && !to.isBlank()) {
            return services.registry().find(to).filter(PackageManagerAdapter::isAvailable);
        }
        return services.registry().available().stream().findFirst();
    }

    private void printPlan(MigrationPlan plan, PackageManagerAdapter target) {
        List<MigrationItem> resolved = plan.withStatus(MigrationStatus.RESOLVED);
        List<MigrationItem> ambiguous = plan.withStatus(MigrationStatus.AMBIGUOUS);
        List<MigrationItem> unresolved = plan.withStatus(MigrationStatus.UNRESOLVED);

        System.out.printf("Migration plan via %s:%n", target.displayName());
        System.out.printf("  %d to install, %d need review, %d unavailable.%n%n",
                resolved.size(), ambiguous.size(), unresolved.size());

        if (!resolved.isEmpty()) {
            System.out.println("Will install:");
            for (MigrationItem item : resolved) {
                System.out.printf("  %s  (from %s %s)%n",
                        item.target().value(),
                        item.source().manager().value(),
                        item.source().name().value());
            }
            System.out.println();
        }
        if (!ambiguous.isEmpty()) {
            System.out.println("Need review (no exact match — verify the right package):");
            for (MigrationItem item : ambiguous) {
                String candidates = item.candidates().stream()
                        .map(PackageName::value)
                        .limit(5)
                        .collect(Collectors.joining(", "));
                System.out.printf("  %s -> candidates: %s%n",
                        item.source().name().value(), candidates);
            }
            System.out.println();
        }
        if (!unresolved.isEmpty()) {
            System.out.println("Not available on target:");
            for (MigrationItem item : unresolved) {
                System.out.printf("  %s%n", item.source().name().value());
            }
            System.out.println();
        }
    }

    private static boolean confirm(int count, String managerName) {
        System.out.printf("Install %d package(s) via %s? [y/N] ", count, managerName);
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return false;
        }
        String answer = scanner.nextLine().strip().toLowerCase();
        return answer.equals("y") || answer.equals("yes");
    }

    private static int install(List<MigrationItem> resolved, PackageManagerAdapter target) {
        int ok = 0;
        for (MigrationItem item : resolved) {
            PackageName name = item.target(); // RESOLVED items always carry a target name
            System.out.printf("Installing %s ...%n", name.value());
            if (target.install(name)) {
                ok++;
            } else {
                System.out.printf("  failed: %s%n", name.value());
            }
        }
        System.out.printf("%nInstalled %d of %d package(s).%n", ok, resolved.size());
        return ok == resolved.size() ? 0 : 1;
    }
}
