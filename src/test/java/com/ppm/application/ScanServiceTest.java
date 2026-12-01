package com.ppm.application;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageManagerId;
import com.ppm.domain.model.Snapshot;
import com.ppm.domain.repository.SnapshotRepository;
import com.ppm.infrastructure.pm.PackageManagerAdapter;
import com.ppm.infrastructure.pm.PackageManagerRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScanServiceTest {

    @Mock
    SnapshotRepository repository;

    @Mock
    PackageManagerAdapter brew;

    @Test
    void scanAndSaveCollectsFromAvailableManagersAndPersists() {
        when(brew.id()).thenReturn(PackageManagerId.of("brew"));
        when(brew.isAvailable()).thenReturn(true);
        when(brew.listInstalled()).thenReturn(List.of(
                InstalledPackage.of("brew", "git", "2.43.0"),
                InstalledPackage.of("brew", "wget", "1.21")));

        PackageManagerRegistry registry = new PackageManagerRegistry(List.of(brew));
        ScanService service = new ScanService(new PackageQueryService(registry), repository);

        Snapshot snapshot = service.scanAndSave("mac");

        assertEquals(2, snapshot.size());
        verify(repository).save(snapshot);
    }
}
