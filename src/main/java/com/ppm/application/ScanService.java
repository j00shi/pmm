package com.ppm.application;

import com.ppm.domain.model.Snapshot;
import com.ppm.domain.repository.SnapshotRepository;

import java.util.Objects;
import java.util.Optional;

/**
 * Application service that captures the installed packages of every detected
 * manager into a named {@link Snapshot} and persists it.
 */
public final class ScanService {

    private final PackageQueryService queryService;
    private final SnapshotRepository repository;

    public ScanService(PackageQueryService queryService, SnapshotRepository repository) {
        this.queryService = Objects.requireNonNull(queryService, "queryService must not be null");
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
    }

    /** Build an in-memory snapshot of the current system without persisting it. */
    public Snapshot scan(String name) {
        Snapshot snapshot = Snapshot.create(name);
        snapshot.addPackages(queryService.installedPackages(Optional.empty()));
        return snapshot;
    }

    /** Build a snapshot and persist it via the repository. */
    public Snapshot scanAndSave(String name) {
        Snapshot snapshot = scan(name);
        repository.save(snapshot);
        return snapshot;
    }
}
