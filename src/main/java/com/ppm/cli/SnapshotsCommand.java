package com.ppm.cli;

import com.ppm.cli.support.PmmServices;
import com.ppm.cli.support.TablePrinter;
import com.ppm.domain.model.Snapshot;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * {@code pmm snapshots} — list saved snapshots, or delete one with
 * {@code --delete <name>}.
 */
@Command(
        name = "snapshots",
        description = "List saved snapshots (or delete one).",
        mixinStandardHelpOptions = true)
public final class SnapshotsCommand implements Callable<Integer> {

    @Option(names = {"-d", "--delete"}, paramLabel = "<name>",
            description = "Delete the named snapshot instead of listing.")
    private String deleteName;

    @Override
    public Integer call() {
        PmmServices services = PmmServices.createDefault();

        if (deleteName != null && !deleteName.isBlank()) {
            boolean deleted = services.snapshotService().delete(deleteName);
            if (deleted) {
                System.out.printf("Deleted snapshot '%s'.%n", deleteName);
                return 0;
            }
            System.err.printf("error: no snapshot named '%s'.%n", deleteName);
            return 2;
        }

        List<Snapshot> snapshots = services.snapshotService().list();
        if (snapshots.isEmpty()) {
            System.out.println("No snapshots saved yet. Run 'pmm scan' to create one.");
            return 0;
        }

        List<List<String>> rows = new ArrayList<>();
        for (Snapshot snapshot : snapshots) {
            rows.add(List.of(
                    snapshot.name(),
                    snapshot.osName(),
                    String.valueOf(snapshot.size()),
                    snapshot.createdAt().toString()));
        }
        TablePrinter.print(System.out, List.of("NAME", "OS", "PACKAGES", "CREATED"), rows);
        return 0;
    }
}
