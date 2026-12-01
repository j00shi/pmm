package com.ppm.infrastructure.process;

/**
 * Thrown when an external command cannot be started (e.g. the executable is
 * missing or the process is interrupted). A non-zero exit code is <em>not</em>
 * an error here — that is reported via {@link ProcessResult#exitCode()}.
 */
public class ProcessExecutionException extends RuntimeException {

    public ProcessExecutionException(String message, Throwable cause) {
        super(message, cause);
    }
}
