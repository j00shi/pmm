package com.ppm.domain.service;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.MigrationItem;
import com.ppm.domain.model.MigrationStatus;
import com.ppm.domain.model.SearchHit;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NameMapperTest {

    private final NameMapper mapper = new NameMapper();

    @Test
    void exactNameMatchResolves() {
        InstalledPackage source = InstalledPackage.of("apt", "git", "2.39.0");
        MigrationItem item = mapper.map(source, List.of(
                SearchHit.of("brew", "git", ""),
                SearchHit.of("brew", "git-lfs", "")));

        assertEquals(MigrationStatus.RESOLVED, item.status());
        assertEquals("git", item.target().value());
    }

    @Test
    void exactMatchIsCaseInsensitive() {
        InstalledPackage source = InstalledPackage.of("apt", "Firefox", "120");
        MigrationItem item = mapper.map(source, List.of(SearchHit.of("brew", "firefox", "")));

        assertEquals(MigrationStatus.RESOLVED, item.status());
        assertEquals("firefox", item.target().value());
    }

    @Test
    void noExactMatchButCandidatesIsAmbiguous() {
        InstalledPackage source = InstalledPackage.of("apt", "python3", "3.11");
        MigrationItem item = mapper.map(source, List.of(
                SearchHit.of("brew", "python@3.11", ""),
                SearchHit.of("brew", "python@3.12", "")));

        assertEquals(MigrationStatus.AMBIGUOUS, item.status());
        assertTrue(item.targetName().isEmpty());
        assertEquals(2, item.candidates().size());
    }

    @Test
    void noCandidatesIsUnresolved() {
        InstalledPackage source = InstalledPackage.of("apt", "some-obscure-pkg", "1.0");
        MigrationItem item = mapper.map(source, List.of());

        assertEquals(MigrationStatus.UNRESOLVED, item.status());
        assertTrue(item.candidates().isEmpty());
    }
}
