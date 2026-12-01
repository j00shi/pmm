package com.ppm.infrastructure.process;

import java.util.List;

/**
 * Result of running an external command: its exit code and captured output.
 */
public record ProcessResult(int exitCode, List<String> stdoutLines, String stderr) {

    public ProcessResult {
        stdoutLines = stdoutLines == null ? List.of() : List.copyOf(stdoutLines);
        stderr = stderr == null ? "" : stderr;
    }

    public boolean isSuccess() {
        return exitCode == 0;
    }
}
