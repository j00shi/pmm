package com.ppm.infrastructure.pm.custom;

import com.ppm.infrastructure.pm.PackageManagerAdapter;
import com.ppm.infrastructure.process.ProcessExecutor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomAdapterLoaderTest {

    @TempDir
    Path dir;

    private final ProcessExecutor executor = Mockito.mock(ProcessExecutor.class);
    private final CustomAdapterLoader loader = new CustomAdapterLoader();

    @Test
    void missingFileYieldsNoAdapters() {
        List<PackageManagerAdapter> adapters = loader.load(dir.resolve("absent.json"), executor);
        assertTrue(adapters.isEmpty());
    }

    @Test
    void loadsDefinitionsFromJson() throws IOException {
        Path file = dir.resolve("custom-pms.json");
        Files.writeString(file, """
                [
                  {
                    "id": "go",
                    "displayName": "Go modules",
                    "command": "go",
                    "listArgs": ["list"],
                    "searchArgs": ["search", "{query}"],
                    "installArgs": ["install", "{package}"]
                  }
                ]
                """);

        List<PackageManagerAdapter> adapters = loader.load(file, executor);

        assertEquals(1, adapters.size());
        assertEquals("go", adapters.get(0).id().value());
        assertEquals("Go modules", adapters.get(0).displayName());
    }
}
