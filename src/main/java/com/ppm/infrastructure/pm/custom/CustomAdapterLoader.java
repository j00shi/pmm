package com.ppm.infrastructure.pm.custom;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ppm.infrastructure.pm.PackageManagerAdapter;
import com.ppm.infrastructure.process.ProcessExecutor;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads user-defined package managers from a JSON file (an array of
 * {@link CustomAdapterDefinition}) and turns each into a
 * {@link ConfigurableAdapter}. A missing file simply yields no adapters.
 */
public final class CustomAdapterLoader {

    private final ObjectMapper mapper = new ObjectMapper();

    public List<PackageManagerAdapter> load(Path file, ProcessExecutor executor) {
        if (file == null || !Files.isRegularFile(file)) {
            return List.of();
        }
        try {
            CustomAdapterDefinition[] definitions =
                    mapper.readValue(file.toFile(), CustomAdapterDefinition[].class);
            List<PackageManagerAdapter> adapters = new ArrayList<>();
            for (CustomAdapterDefinition definition : definitions) {
                if (definition.id != null && definition.command != null) {
                    adapters.add(new ConfigurableAdapter(executor, definition));
                }
            }
            return adapters;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read custom package managers from " + file, e);
        }
    }
}
