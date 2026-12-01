package com.ppm.infrastructure.pm;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageManagerId;
import com.ppm.domain.model.SearchHit;
import com.ppm.infrastructure.process.ProcessExecutor;
import com.ppm.infrastructure.process.ProcessResult;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Base class for adapters that drive a package manager via its command-line
 * executable. Holds the shared {@link ProcessExecutor}, implements availability
 * detection by looking the executable up on {@code PATH}, and offers small
 * helpers for running the executable and collecting its stdout.
 *
 * <p>Pulling these responsibilities up here keeps each concrete adapter focused
 * on the one thing that differs between managers: parsing their output (DRY).</p>
 */
public abstract class AbstractProcessAdapter implements PackageManagerAdapter {

    private static final boolean IS_WINDOWS =
            System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");

    protected final ProcessExecutor executor;
    private final PackageManagerId id;
    private final String displayName;
    private final String commandName;

    protected AbstractProcessAdapter(ProcessExecutor executor,
                                     String id,
                                     String displayName,
                                     String commandName) {
        this.executor = Objects.requireNonNull(executor, "executor must not be null");
        this.id = PackageManagerId.of(id);
        this.displayName = Objects.requireNonNull(displayName, "displayName must not be null");
        this.commandName = Objects.requireNonNull(commandName, "commandName must not be null");
    }

    @Override
    public PackageManagerId id() {
        return id;
    }

    @Override
    public String displayName() {
        return displayName;
    }

    @Override
    public boolean isAvailable() {
        return isOnPath(commandName);
    }

    /** Run the manager's executable with the given arguments. */
    protected ProcessResult run(String... args) {
        List<String> command = new ArrayList<>();
        command.add(commandName);
        command.addAll(List.of(args));
        return executor.execute(command);
    }

    /**
     * Run an arbitrary command (not necessarily this manager's executable, e.g.
     * one prefixed with {@code sudo}) and report whether it succeeded. Used by
     * install operations.
     */
    protected boolean execSuccess(String... command) {
        return executor.execute(List.of(command)).isSuccess();
    }

    /**
     * Run the executable and return its stdout lines, or an empty list when the
     * command fails (so a broken/absent manager degrades gracefully rather than
     * aborting a scan of every manager).
     */
    protected List<String> runLines(String... args) {
        ProcessResult result = run(args);
        return result.isSuccess() ? result.stdoutLines() : List.of();
    }

    /** Build an {@link InstalledPackage} for this adapter's manager. */
    protected InstalledPackage pkg(String name, String version) {
        return InstalledPackage.of(id().value(), name, version);
    }

    /** Build a {@link SearchHit} for this adapter's manager. */
    protected SearchHit hit(String name, String description) {
        return SearchHit.of(id().value(), name, description);
    }

    /** Split a line on runs of whitespace, dropping empty leading/trailing tokens. */
    protected static List<String> whitespaceTokens(String line) {
        String trimmed = line.strip();
        if (trimmed.isEmpty()) {
            return List.of();
        }
        return List.of(trimmed.split("\\s+"));
    }

    /** Locate an executable on the {@code PATH} environment variable. */
    private static boolean isOnPath(String command) {
        String path = System.getenv("PATH");
        if (path == null || path.isBlank()) {
            return false;
        }
        for (String dir : path.split(File.pathSeparator)) {
            if (dir.isBlank()) {
                continue;
            }
            Path base = Path.of(dir);
            if (isExecutableFile(base.resolve(command))) {
                return true;
            }
            if (IS_WINDOWS) {
                for (String ext : List.of(".exe", ".cmd", ".bat")) {
                    if (isExecutableFile(base.resolve(command + ext))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isExecutableFile(Path candidate) {
        return Files.isRegularFile(candidate) && Files.isExecutable(candidate);
    }
}
