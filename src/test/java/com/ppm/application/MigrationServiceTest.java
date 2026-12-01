package com.ppm.application;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.MigrationPlan;
import com.ppm.domain.model.MigrationStatus;
import com.ppm.domain.model.PackageManagerId;
import com.ppm.domain.model.SearchHit;
import com.ppm.domain.model.Snapshot;
import com.ppm.domain.service.NameMapper;
import com.ppm.infrastructure.pm.PackageManagerAdapter;
import com.ppm.infrastructure.pm.PackageManagerRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MigrationServiceTest {

    @Mock
    PackageManagerAdapter currentSystem; // represents what is already installed (apt)

    @Mock
    PackageManagerAdapter target;        // where we migrate to (brew)

    @Test
    void planSkipsInstalledResolvesExactAndFlagsAmbiguous() {
        // Current system already has git installed.
        when(currentSystem.id()).thenReturn(PackageManagerId.of("apt"));
        when(currentSystem.isAvailable()).thenReturn(true);
        when(currentSystem.listInstalled()).thenReturn(List.of(
                InstalledPackage.of("apt", "git", "2.39.0")));

        // Target (brew) catalogue responses.
        when(target.id()).thenReturn(PackageManagerId.of("brew"));
        when(target.search("wget")).thenReturn(List.of(SearchHit.of("brew", "wget", "")));
        when(target.search("python3")).thenReturn(List.of(SearchHit.of("brew", "python@3.11", "")));

        Snapshot source = Snapshot.create("ubuntu");
        source.addPackage(InstalledPackage.of("apt", "git", "2.39.0"));     // already installed
        source.addPackage(InstalledPackage.of("apt", "wget", "1.21"));      // exact match -> resolved
        source.addPackage(InstalledPackage.of("apt", "python3", "3.11"));   // no exact -> ambiguous

        PackageManagerRegistry registry = new PackageManagerRegistry(List.of(currentSystem));
        MigrationService service =
                new MigrationService(new PackageQueryService(registry), new NameMapper());

        MigrationPlan plan = service.plan(source, target);

        assertEquals(2, plan.items().size()); // git was skipped
        assertEquals(1, plan.withStatus(MigrationStatus.RESOLVED).size());
        assertEquals("wget", plan.withStatus(MigrationStatus.RESOLVED).get(0).target().value());
        assertEquals(1, plan.withStatus(MigrationStatus.AMBIGUOUS).size());
        verify(target, never()).search("git"); // already installed, never queried
    }
}
