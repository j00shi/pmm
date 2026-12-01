package com.ppm.infrastructure.persistence;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.Snapshot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonSnapshotRepositoryTest {

    @TempDir
    Path dir;

    @Test
    void savedSnapshotRoundTripsThroughJson() {
        JsonSnapshotRepository repo = new JsonSnapshotRepository(dir);
        Snapshot snapshot = Snapshot.create("mac");
        snapshot.addPackage(InstalledPackage.of("brew", "git", "2.43.0"));
        snapshot.addPackage(InstalledPackage.of("brew", "wget", "1.21"));

        repo.save(snapshot);
        Optional<Snapshot> loaded = repo.findByName("mac");

        assertTrue(loaded.isPresent());
        assertEquals(2, loaded.get().size());
        assertEquals(snapshot.packages(), loaded.get().packages());
        assertEquals(snapshot.createdAt(), loaded.get().createdAt());
    }

    @Test
    void findByNameReturnsEmptyWhenMissing() {
        JsonSnapshotRepository repo = new JsonSnapshotRepository(dir);
        assertTrue(repo.findByName("nope").isEmpty());
        assertFalse(repo.exists("nope"));
    }

    @Test
    void saveOverwritesExistingSnapshot() {
        JsonSnapshotRepository repo = new JsonSnapshotRepository(dir);
        Snapshot first = Snapshot.create("mac");
        first.addPackage(InstalledPackage.of("brew", "git", "2.43.0"));
        repo.save(first);

        Snapshot second = Snapshot.create("mac");
        second.addPackage(InstalledPackage.of("brew", "vim", "9.1"));
        repo.save(second);

        assertEquals(1, repo.findByName("mac").orElseThrow().size());
    }

    @Test
    void findAllReturnsEverySavedSnapshot() {
        JsonSnapshotRepository repo = new JsonSnapshotRepository(dir);
        repo.save(Snapshot.create("mac"));
        repo.save(Snapshot.create("server"));

        List<Snapshot> all = repo.findAll();
        assertEquals(2, all.size());
    }

    @Test
    void deleteRemovesSnapshot() {
        JsonSnapshotRepository repo = new JsonSnapshotRepository(dir);
        repo.save(Snapshot.create("mac"));

        assertTrue(repo.deleteByName("mac"));
        assertFalse(repo.exists("mac"));
        assertFalse(repo.deleteByName("mac"));
    }

    @Test
    void locationOfPointsAtTheJsonFile() {
        JsonSnapshotRepository repo = new JsonSnapshotRepository(dir);
        String location = repo.locationOf("mac");

        assertTrue(location.endsWith("mac.json"));
        assertTrue(location.contains(dir.getFileName().toString()));
    }
}
