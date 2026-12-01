package com.ppm.infrastructure.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.Snapshot;
import com.ppm.domain.repository.SnapshotRepository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * {@link SnapshotRepository} that stores each snapshot as a JSON file
 * ({@code <name>.json}) inside a directory, using Jackson.
 *
 * <p>The directory is injected so that production uses {@code ~/.pmm/snapshots}
 * while tests use a temporary directory.</p>
 */
public final class JsonSnapshotRepository implements SnapshotRepository {

    private static final String EXTENSION = ".json";

    private final Path directory;
    private final ObjectMapper mapper;

    public JsonSnapshotRepository(Path directory) {
        this.directory = Objects.requireNonNull(directory, "directory must not be null");
        this.mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    }

    /** Repository rooted at the user's default {@code ~/.pmm/snapshots} directory. */
    public static JsonSnapshotRepository userDefault() {
        return new JsonSnapshotRepository(PmmPaths.snapshotsDir());
    }

    @Override
    public void save(Snapshot snapshot) {
        Objects.requireNonNull(snapshot, "snapshot must not be null");
        try {
            Files.createDirectories(directory);
            mapper.writeValue(fileFor(snapshot.name()).toFile(), toDto(snapshot));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to save snapshot: " + snapshot.name(), e);
        }
    }

    @Override
    public Optional<Snapshot> findByName(String name) {
        Path file = fileFor(name);
        if (!Files.isRegularFile(file)) {
            return Optional.empty();
        }
        return Optional.of(read(file));
    }

    @Override
    public List<Snapshot> findAll() {
        if (!Files.isDirectory(directory)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(directory)) {
            List<Snapshot> result = new ArrayList<>();
            files.filter(p -> p.getFileName().toString().endsWith(EXTENSION))
                    .sorted()
                    .forEach(p -> result.add(read(p)));
            return result;
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to list snapshots in " + directory, e);
        }
    }

    @Override
    public boolean deleteByName(String name) {
        try {
            return Files.deleteIfExists(fileFor(name));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to delete snapshot: " + name, e);
        }
    }

    @Override
    public boolean exists(String name) {
        return Files.isRegularFile(fileFor(name));
    }

    @Override
    public String locationOf(String name) {
        return fileFor(name).toAbsolutePath().toString();
    }

    private Path fileFor(String name) {
        return directory.resolve(name.trim() + EXTENSION);
    }

    private Snapshot read(Path file) {
        try {
            return toDomain(mapper.readValue(file.toFile(), SnapshotDto.class));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read snapshot: " + file, e);
        }
    }

    // --- mapping -----------------------------------------------------------

    private static SnapshotDto toDto(Snapshot snapshot) {
        SnapshotDto dto = new SnapshotDto();
        dto.name = snapshot.name();
        dto.createdAt = snapshot.createdAt().toString();
        dto.osName = snapshot.osName();
        for (InstalledPackage pkg : snapshot.packages()) {
            SnapshotDto.PackageDto p = new SnapshotDto.PackageDto();
            p.manager = pkg.manager().value();
            p.name = pkg.name().value();
            p.version = pkg.version().value();
            dto.packages.add(p);
        }
        return dto;
    }

    private static Snapshot toDomain(SnapshotDto dto) {
        Snapshot snapshot = new Snapshot(dto.name, Instant.parse(dto.createdAt), dto.osName);
        if (dto.packages != null) {
            for (SnapshotDto.PackageDto p : dto.packages) {
                snapshot.addPackage(InstalledPackage.of(p.manager, p.name, p.version));
            }
        }
        return snapshot;
    }
}
