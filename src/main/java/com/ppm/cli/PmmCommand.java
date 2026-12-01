package com.ppm.cli;

import picocli.CommandLine.Command;

/**
 * Root command for the {@code pmm} CLI. It carries no behaviour of its own;
 * running {@code pmm} with no subcommand prints the usage help listing every
 * available subcommand.
 *
 * <p>Subcommands are registered on this class via the {@code subcommands}
 * attribute as they are implemented.</p>
 */
@Command(
        name = "pmm",
        header = "Package Manager Manager — a unified view across package managers.",
        description = "Detect, list, snapshot, compare and migrate packages across the "
                + "package managers installed on your system.",
        mixinStandardHelpOptions = true,
        version = "pmm 1.0-SNAPSHOT",
        synopsisSubcommandLabel = "COMMAND",
        subcommands = {
                ScanCommand.class,
                ListCommand.class,
                SnapshotsCommand.class,
                DiffCommand.class,
                SearchCommand.class,
                DedupeCommand.class,
                SyncCommand.class,
                ManagersCommand.class,
        })
public final class PmmCommand implements Runnable {

    @Override
    public void run() {
        // With no subcommand, show usage help via the mixin's behaviour.
        // Returning here lets picocli print the help and the usage footer.
        new picocli.CommandLine(this).usage(System.out);
    }
}
