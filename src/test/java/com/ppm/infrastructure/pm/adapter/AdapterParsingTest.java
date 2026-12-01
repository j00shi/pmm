package com.ppm.infrastructure.pm.adapter;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.infrastructure.pm.PackageManagerAdapter;
import com.ppm.infrastructure.process.ProcessExecutor;
import com.ppm.infrastructure.process.ProcessResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

/**
 * Adapter parsing tests. The {@link ProcessExecutor} is mocked so that canned
 * package-manager output is parsed without starting any real process — this is
 * the project's headline demonstration of mocking.
 */
@ExtendWith(MockitoExtension.class)
class AdapterParsingTest {

    @Mock
    ProcessExecutor executor;

    private void stubStdout(String... lines) {
        when(executor.execute(anyList())).thenReturn(new ProcessResult(0, List.of(lines), ""));
    }

    private InstalledPackage onlyPackage(PackageManagerAdapter adapter) {
        List<InstalledPackage> packages = adapter.listInstalled();
        assertEquals(1, packages.size());
        return packages.get(0);
    }

    @Test
    void homebrewParsesNameAndFirstVersion() {
        stubStdout("git 2.43.0", "python@3.11 3.11.5 3.11.4");
        List<InstalledPackage> packages = new HomebrewAdapter(executor).listInstalled();

        assertEquals(2, packages.size());
        assertEquals("git", packages.get(0).name().value());
        assertEquals("2.43.0", packages.get(0).version().value());
        assertEquals("python@3.11", packages.get(1).name().value());
        assertEquals("3.11.5", packages.get(1).version().value());
    }

    @Test
    void aptParsesNameBeforeSlashAndVersion() {
        stubStdout("Listing...", "git/now 1:2.39.2-1.1 arm64 [installed,local]");
        InstalledPackage pkg = onlyPackage(new AptAdapter(executor));

        assertEquals("git", pkg.name().value());
        assertEquals("1:2.39.2-1.1", pkg.version().value());
        assertEquals("apt", pkg.manager().value());
    }

    @Test
    void dnfStripsArchAndSkipsHeader() {
        stubStdout("Installed Packages", "git.x86_64   2.43.0-1.fc39   @updates");
        InstalledPackage pkg = onlyPackage(new DnfAdapter(executor));

        assertEquals("git", pkg.name().value());
        assertEquals("2.43.0-1.fc39", pkg.version().value());
    }

    @Test
    void pacmanParsesNameAndVersion() {
        stubStdout("git 2.43.0-1", "vim 9.1.0-1");
        List<InstalledPackage> packages = new PacmanAdapter(executor).listInstalled();

        assertEquals(2, packages.size());
        assertEquals("git", packages.get(0).name().value());
        assertEquals("2.43.0-1", packages.get(0).version().value());
    }

    @Test
    void flatpakParsesTabSeparatedColumns() {
        stubStdout("org.gimp.GIMP\t2.10.38", "org.videolan.VLC\t3.0.20");
        List<InstalledPackage> packages = new FlatpakAdapter(executor).listInstalled();

        assertEquals(2, packages.size());
        assertEquals("org.gimp.GIMP", packages.get(0).name().value());
        assertEquals("2.10.38", packages.get(0).version().value());
    }

    @Test
    void snapSkipsHeaderRow() {
        stubStdout("Name    Version   Rev   Tracking      Publisher   Notes",
                "firefox 115.0     2800  latest/stable mozilla     -");
        InstalledPackage pkg = onlyPackage(new SnapAdapter(executor));

        assertEquals("firefox", pkg.name().value());
        assertEquals("115.0", pkg.version().value());
    }

    @Test
    void wingetParsesByColumnOffsets() {
        stubStdout(
                "Name                 Id                      Version      Available    Source",
                "-----------------------------------------------------------------------------",
                "Mozilla Firefox      Mozilla.Firefox         120.0        121.0        winget",
                "Git                  Git.Git                 2.43.0                    winget");
        List<InstalledPackage> packages = new WingetAdapter(executor).listInstalled();

        assertEquals(2, packages.size());
        assertEquals("Mozilla Firefox", packages.get(0).name().value());
        assertEquals("120.0", packages.get(0).version().value());
        assertEquals("Git", packages.get(1).name().value());
        assertEquals("2.43.0", packages.get(1).version().value());
    }

    @Test
    void failedCommandYieldsNoPackages() {
        when(executor.execute(anyList())).thenReturn(new ProcessResult(1, List.of(), "not found"));
        assertTrue(new HomebrewAdapter(executor).listInstalled().isEmpty());
    }
}
