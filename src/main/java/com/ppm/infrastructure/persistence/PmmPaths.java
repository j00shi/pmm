package com.ppm.infrastructure.persistence;

import java.nio.file.Path;

/**
 * Resolves the on-disk locations PMM uses. The base directory is
 * {@code ~/.pmm}, overridable via the {@code PMM_HOME} environment variable
 * (useful for testing and for keeping machines isolated).
 */
public final class PmmPaths {

    private PmmPaths() {
    }

    public static Path baseDir() {
        String override = System.getenv("PMM_HOME");
        if (override != null && !override.isBlank()) {
            return Path.of(override);
        }
        return Path.of(System.getProperty("user.home"), ".pmm");
    }

    public static Path snapshotsDir() {
        return baseDir().resolve("snapshots");
    }

    public static Path customManagersFile() {
        return baseDir().resolve("custom-pms.json");
    }
}
