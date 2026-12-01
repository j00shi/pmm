package com.ppm.cli;

import com.ppm.cli.support.PmmServices;
import com.ppm.domain.model.Snapshot;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Callable;

/**
 * {@code pmm scan} — detect installed package managers and save a snapshot of
 * the packages they report.
 */
@Command(
        name = "scan",
        description = "Detect package managers and snapshot installed packages.",
        mixinStandardHelpOptions = true)
public final class ScanCommand implements Callable<Integer> {

    @Option(names = {"-n", "--name"},
            description = "Name for the saved snapshot (default: a timestamp).")
    private String name;

    @Override
    public Integer call() {
        PmmServices services = PmmServices.createDefault();
        String snapshotName = (name != null && !name.isBlank()) ? name.trim() : defaultName();

        Snapshot snapshot = services.scanService().scanAndSave(snapshotName);

        long managerCount = snapshot.packages().stream()
                .map(p -> p.manager().value())
                .distinct()
                .count();
        System.out.printf("Saved snapshot '%s' with %d package(s) across %d manager(s).%n",
                snapshot.name(), snapshot.size(), managerCount);
        System.out.printf("  at %s%n", services.snapshotRepository().locationOf(snapshot.name()));
        return 0;
    }

    private static String defaultName() {
        return "snapshot-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
    }
}
