package com.ppm.application;

import com.ppm.domain.model.DiffResult;
import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.Snapshot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiffServiceTest {

    private final DiffService service = new DiffService();

    private static Snapshot snapshot(String name, InstalledPackage... packages) {
        Snapshot snapshot = Snapshot.create(name);
        for (InstalledPackage pkg : packages) {
            snapshot.addPackage(pkg);
        }
        return snapshot;
    }

    @Test
    void classifiesMissingAddedAndChanged() {
        Snapshot source = snapshot("src",
                InstalledPackage.of("brew", "git", "2.43.0"),
                InstalledPackage.of("brew", "wget", "1.21"));
        Snapshot target = snapshot("tgt",
                InstalledPackage.of("brew", "git", "2.44.0"),   // changed
                InstalledPackage.of("brew", "curl", "8.6.0"));  // added
        // wget is missing in target

        DiffResult result = service.diff(source, target);

        assertEquals(1, result.missing().size());
        assertEquals("wget", result.missing().get(0).name().value());

        assertEquals(1, result.added().size());
        assertEquals("curl", result.added().get(0).name().value());

        assertEquals(1, result.changed().size());
        assertEquals("2.43.0", result.changed().get(0).source().value());
        assertEquals("2.44.0", result.changed().get(0).target().value());

        assertFalse(result.isIdentical());
    }

    @Test
    void identicalSnapshotsProduceNoDifferences() {
        Snapshot a = snapshot("a", InstalledPackage.of("brew", "git", "2.43.0"));
        Snapshot b = snapshot("b", InstalledPackage.of("brew", "git", "2.43.0"));

        assertTrue(service.diff(a, b).isIdentical());
    }
}
