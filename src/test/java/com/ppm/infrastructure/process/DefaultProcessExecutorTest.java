package com.ppm.infrastructure.process;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration-style tests for the real {@link DefaultProcessExecutor} using
 * {@code echo}/{@code false}, which exist on macOS and Linux.
 */
@DisabledOnOs(OS.WINDOWS)
class DefaultProcessExecutorTest {

    private final DefaultProcessExecutor executor = new DefaultProcessExecutor();

    @Test
    void capturesStdoutAndZeroExit() {
        ProcessResult result = executor.execute(List.of("echo", "hello world"));

        assertTrue(result.isSuccess());
        assertEquals(List.of("hello world"), result.stdoutLines());
    }

    @Test
    void reportsNonZeroExitWithoutThrowing() {
        ProcessResult result = executor.execute(List.of("false"));
        assertFalse(result.isSuccess());
    }

    @Test
    void missingExecutableThrows() {
        assertThrows(ProcessExecutionException.class,
                () -> executor.execute(List.of("pmm-no-such-binary-xyz")));
    }

    @Test
    void emptyCommandIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> executor.execute(List.of()));
    }
}
