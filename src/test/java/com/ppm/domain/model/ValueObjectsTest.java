package com.ppm.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValueObjectsTest {

    @Test
    void packageManagerIdIsLowerCasedAndTrimmed() {
        assertEquals("brew", PackageManagerId.of("  BREW  ").value());
    }

    @Test
    void packageManagerIdRejectsBlank() {
        assertThrows(IllegalArgumentException.class, () -> PackageManagerId.of("   "));
    }

    @Test
    void equalManagerIdsAreValueEqual() {
        assertEquals(PackageManagerId.of("APT"), PackageManagerId.of("apt"));
    }

    @Test
    void packageNameKeepsCaseButTrims() {
        assertEquals("Firefox", PackageName.of("  Firefox ").value());
    }

    @Test
    void blankVersionBecomesUnknown() {
        PackageVersion version = PackageVersion.of("   ");
        assertFalse(version.isKnown());
        assertEquals(PackageVersion.UNKNOWN, version);
    }

    @Test
    void knownVersionReportsKnown() {
        assertTrue(PackageVersion.of("1.2.3").isKnown());
    }

    @Test
    void coordinateExposesManagerAndName() {
        PackageCoordinate coordinate = PackageCoordinate.of("brew", "git");
        assertEquals(PackageManagerId.of("brew"), coordinate.manager());
        assertEquals(PackageName.of("git"), coordinate.name());
        assertEquals("brew:git", coordinate.toString());
    }

    @Test
    void installedPackageConvenienceAccessors() {
        InstalledPackage pkg = InstalledPackage.of("brew", "git", "2.43.0");
        assertEquals(PackageManagerId.of("brew"), pkg.manager());
        assertEquals(PackageName.of("git"), pkg.name());
        assertEquals(PackageVersion.of("2.43.0"), pkg.version());
    }

    @Test
    void installedPackagesWithSameValuesAreEqual() {
        assertEquals(
                InstalledPackage.of("brew", "git", "2.43.0"),
                InstalledPackage.of("brew", "git", "2.43.0"));
        assertNotEquals(
                InstalledPackage.of("brew", "git", "2.43.0"),
                InstalledPackage.of("apt", "git", "2.43.0"));
    }
}
