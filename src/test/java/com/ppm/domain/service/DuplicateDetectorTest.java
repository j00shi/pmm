package com.ppm.domain.service;

import com.ppm.domain.model.DuplicateGroup;
import com.ppm.domain.model.InstalledPackage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DuplicateDetectorTest {

    private final DuplicateDetector detector = new DuplicateDetector();

    @Test
    void detectsSameNameAcrossManagers() {
        List<DuplicateGroup> groups = detector.detect(List.of(
                InstalledPackage.of("brew", "git", "2.43.0"),
                InstalledPackage.of("apt", "git", "2.39.0"),
                InstalledPackage.of("brew", "wget", "1.21")));

        assertEquals(1, groups.size());
        assertEquals("git", groups.get(0).name().value());
        assertEquals(2, groups.get(0).managers().size());
    }

    @Test
    void ignoresSoftwareInstalledViaOnlyOneManager() {
        List<DuplicateGroup> groups = detector.detect(List.of(
                InstalledPackage.of("brew", "git", "2.43.0"),
                InstalledPackage.of("brew", "wget", "1.21")));

        assertTrue(groups.isEmpty());
    }

    @Test
    void matchesNamesCaseInsensitively() {
        List<DuplicateGroup> groups = detector.detect(List.of(
                InstalledPackage.of("brew", "Firefox", "120.0"),
                InstalledPackage.of("flatpak", "firefox", "120.0")));

        assertEquals(1, groups.size());
        assertEquals(2, groups.get(0).occurrences().size());
    }

    @Test
    void sameManagerTwiceIsNotADuplicate() {
        List<DuplicateGroup> groups = detector.detect(List.of(
                InstalledPackage.of("brew", "python", "3.11"),
                InstalledPackage.of("brew", "python", "3.12")));

        assertTrue(groups.isEmpty());
    }
}
