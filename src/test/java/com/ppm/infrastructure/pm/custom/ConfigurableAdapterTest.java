package com.ppm.infrastructure.pm.custom;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageName;
import com.ppm.domain.model.SearchHit;
import com.ppm.infrastructure.process.ProcessExecutor;
import com.ppm.infrastructure.process.ProcessResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConfigurableAdapterTest {

    @Mock
    ProcessExecutor executor;

    private static CustomAdapterDefinition pipLikeDefinition() {
        CustomAdapterDefinition def = new CustomAdapterDefinition();
        def.id = "pip";
        def.displayName = "pip (Python)";
        def.command = "pip";
        def.listArgs = List.of("list");
        def.searchArgs = List.of("search", "{query}");
        def.installArgs = List.of("install", "{package}");
        def.nameIndex = 0;
        def.versionIndex = 1;
        def.skipPrefix = "Package"; // skip the "Package  Version" header line
        return def;
    }

    @Test
    void listParsesByConfiguredColumns() {
        when(executor.execute(anyList()))
                .thenReturn(new ProcessResult(0, List.of(
                        "Package   Version",
                        "requests  2.31.0",
                        "numpy     1.26.4"), ""));

        List<InstalledPackage> packages =
                new ConfigurableAdapter(executor, pipLikeDefinition()).listInstalled();

        assertEquals(2, packages.size());
        assertEquals("requests", packages.get(0).name().value());
        assertEquals("2.31.0", packages.get(0).version().value());
    }

    @Test
    void searchSubstitutesQueryPlaceholder() {
        when(executor.execute(anyList()))
                .thenReturn(new ProcessResult(0, List.of("flask 3.0.0"), ""));

        List<SearchHit> hits =
                new ConfigurableAdapter(executor, pipLikeDefinition()).search("flask");

        assertEquals(1, hits.size());
        assertEquals("flask", hits.get(0).name().value());

        ArgumentCaptor<List<String>> captor = ArgumentCaptor.forClass(List.class);
        verify(executor).execute(captor.capture());
        assertEquals(List.of("pip", "search", "flask"), captor.getValue());
    }

    @Test
    void installSubstitutesPackagePlaceholder() {
        when(executor.execute(anyList())).thenReturn(new ProcessResult(0, List.of(), ""));

        boolean ok = new ConfigurableAdapter(executor, pipLikeDefinition())
                .install(PackageName.of("flask"));

        assertTrue(ok);
        ArgumentCaptor<List<String>> captor = ArgumentCaptor.forClass(List.class);
        verify(executor).execute(captor.capture());
        assertEquals(List.of("pip", "install", "flask"), captor.getValue());
    }
}
