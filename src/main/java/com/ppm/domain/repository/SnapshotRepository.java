package com.ppm.domain.repository;

import com.ppm.domain.model.Snapshot;

import java.util.List;
import java.util.Optional;

/**
 * Repository (in the DDD sense) for {@link Snapshot} aggregates. The interface
 * lives in the domain layer; concrete persistence (JSON files, a database, ...)
 * is an infrastructure concern and must not leak into the domain.
 */
public interface SnapshotRepository {

    /** Persist a snapshot, overwriting any existing one with the same name. */
    void save(Snapshot snapshot);

    Optional<Snapshot> findByName(String name);

    List<Snapshot> findAll();

    /** @return {@code true} if a snapshot was deleted. */
    boolean deleteByName(String name);

    boolean exists(String name);

    /**
     * A human-readable description of where the named snapshot is (or would be)
     * stored, suitable for showing to the user.
     */
    String locationOf(String name);
}
