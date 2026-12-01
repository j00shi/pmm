package com.ppm.infrastructure.process;

import java.util.List;

/**
 * Abstraction over running an external process.
 *
 * <p>Introducing this interface (instead of calling {@link Runtime#exec} or
 * {@link ProcessBuilder} directly inside the adapters) is what makes the
 * package-manager adapters unit-testable: tests substitute a mock that returns
 * canned output, so no real {@code brew}/{@code apt}/... process is ever
 * started.</p>
 */
public interface ProcessExecutor {

    /**
     * Run a command and wait for it to finish.
     *
     * @param command the command and its arguments (e.g. {@code [brew, list, --versions]})
     * @return the exit code and captured stdout/stderr
     * @throws ProcessExecutionException if the process cannot be started
     */
    ProcessResult execute(List<String> command);
}
