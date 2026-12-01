package com.ppm.application;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageManagerId;
import com.ppm.infrastructure.pm.PackageManagerAdapter;
import com.ppm.infrastructure.pm.PackageManagerRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PackageQueryServiceTest {

    @Mock
    PackageManagerAdapter brew;

    @Mock
    PackageManagerAdapter apt;

    @Test
    void unknownManagerFilterThrows() {
        when(brew.id()).thenReturn(PackageManagerId.of("brew"));
        PackageManagerRegistry registry = new PackageManagerRegistry(List.of(brew));
        PackageQueryService service = new PackageQueryService(registry);

        assertThrows(IllegalArgumentException.class,
                () -> service.installedPackages(Optional.of(PackageManagerId.of("apt"))));
    }

    @Test
    void filterQueriesOnlyTheRequestedManager() {
        when(brew.id()).thenReturn(PackageManagerId.of("brew"));
        when(apt.id()).thenReturn(PackageManagerId.of("apt"));
        when(brew.listInstalled()).thenReturn(List.of(InstalledPackage.of("brew", "git", "2.43.0")));

        PackageManagerRegistry registry = new PackageManagerRegistry(List.of(brew, apt));
        PackageQueryService service = new PackageQueryService(registry);

        List<InstalledPackage> result =
                service.installedPackages(Optional.of(PackageManagerId.of("brew")));

        assertEquals(1, result.size());
        verify(apt, never()).listInstalled();
    }

    @Test
    void noFilterAggregatesAvailableManagers() {
        when(brew.id()).thenReturn(PackageManagerId.of("brew"));
        when(apt.id()).thenReturn(PackageManagerId.of("apt"));
        when(brew.isAvailable()).thenReturn(true);
        when(apt.isAvailable()).thenReturn(false);
        when(brew.listInstalled()).thenReturn(List.of(InstalledPackage.of("brew", "git", "2.43.0")));
        // apt is unavailable, so its listInstalled must not be invoked.
        lenient().when(apt.listInstalled()).thenReturn(List.of());

        PackageManagerRegistry registry = new PackageManagerRegistry(List.of(brew, apt));
        PackageQueryService service = new PackageQueryService(registry);

        List<InstalledPackage> result = service.installedPackages(Optional.empty());

        assertEquals(1, result.size());
        verify(apt, never()).listInstalled();
    }
}
