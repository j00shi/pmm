package com.ppm.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SnapshotTest {

    @Test
    void addedPackagesAreRetained() {
        Snapshot snapshot = Snapshot.create("mac");
        snapshot.addPackage(InstalledPackage.of("brew", "git", "2.43.0"));
        snapshot.addPackage(InstalledPackage.of("brew", "wget", "1.21"));

        assertEquals(2, snapshot.size());
        assertFalse(snapshot.isEmpty());
    }

    @Test
    void duplicatePackagesAreDeduplicated() {
        Snapshot snapshot = Snapshot.create("mac");
        snapshot.addPackage(InstalledPackage.of("brew", "git", "2.43.0"));
        snapshot.addPackage(InstalledPackage.of("brew", "git", "2.43.0"));

        assertEquals(1, snapshot.size());
    }

    @Test
    void packagesForFiltersByManager() {
        Snapshot snapshot = Snapshot.create("mac");
        snapshot.addPackage(InstalledPackage.of("brew", "git", "2.43.0"));
        snapshot.addPackage(InstalledPackage.of("apt", "git", "2.39.0"));

        List<InstalledPackage> brewPackages = snapshot.packagesFor(PackageManagerId.of("brew"));
        assertEquals(1, brewPackages.size());
        assertEquals(PackageManagerId.of("brew"), brewPackages.get(0).manager());
    }

    @Test
    void returnedPackageSetIsUnmodifiable() {
        Snapshot snapshot = Snapshot.create("mac");
        snapshot.addPackage(InstalledPackage.of("brew", "git", "2.43.0"));

        assertThrows(UnsupportedOperationException.class,
                () -> snapshot.packages().clear());
    }

    @Test
    void snapshotsAreEqualByName() {
        Snapshot a = new Snapshot("mac", Instant.now(), "Mac OS X");
        Snapshot b = new Snapshot("mac", Instant.EPOCH, "Linux");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void blankNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Snapshot.create("  "));
    }

    @Test
    void createStampsTimeAndOs() {
        Snapshot snapshot = Snapshot.create("mac");
        assertTrue(snapshot.createdAt() != null);
        assertFalse(snapshot.osName().isBlank());
    }
}
