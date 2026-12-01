package com.ppm.application;

import com.ppm.domain.model.Snapshot;
import com.ppm.domain.repository.SnapshotRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Application service for managing saved {@link Snapshot}s and for materialising
 * the current system state as an (unsaved) snapshot used in comparisons.
 */
public final class SnapshotService {

    private final SnapshotRepository repository;
    private final ScanService scanService;

    public SnapshotService(SnapshotRepository repository, ScanService scanService) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.scanService = Objects.requireNonNull(scanService, "scanService must not be null");
    }

    public List<Snapshot> list() {
        return repository.findAll();
    }

    public Optional<Snapshot> find(String name) {
        return repository.findByName(name);
    }

    /** @throws SnapshotNotFoundException if no snapshot with that name exists. */
    public Snapshot require(String name) {
        return repository.findByName(name).orElseThrow(() -> new SnapshotNotFoundException(name));
    }

    public boolean delete(String name) {
        return repository.deleteByName(name);
    }

    /** The current system captured as an in-memory snapshot (not persisted). */
    public Snapshot currentSystem() {
        return scanService.scan("current");
    }
}
