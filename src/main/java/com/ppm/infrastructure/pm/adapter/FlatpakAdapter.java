package com.ppm.infrastructure.pm.adapter;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageName;
import com.ppm.domain.model.SearchHit;
import com.ppm.infrastructure.pm.AbstractProcessAdapter;
import com.ppm.infrastructure.process.ProcessExecutor;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for Flatpak (Linux).
 *
 * <p>Parses {@code flatpak list --app --columns=application,version}, which
 * emits tab-separated columns: {@code org.gimp.GIMP<TAB>2.10.38}.</p>
 */
public final class FlatpakAdapter extends AbstractProcessAdapter {

    public FlatpakAdapter(ProcessExecutor executor) {
        super(executor, "flatpak", "Flatpak", "flatpak");
    }

    @Override
    public List<InstalledPackage> listInstalled() {
        List<InstalledPackage> packages = new ArrayList<>();
        for (String line : runLines("list", "--app", "--columns=application,version")) {
            if (line.isBlank()) {
                continue;
            }
            String[] columns = line.split("\t");
            String name = columns[0].strip();
            if (name.isEmpty() || name.equalsIgnoreCase("Application")) {
                continue; // skip a header row if present
            }
            String version = columns.length > 1 ? columns[1].strip() : "unknown";
            packages.add(pkg(name, version));
        }
        return packages;
    }

    @Override
    public List<SearchHit> search(String query) {
        // 'flatpak search' emits tab columns: Name, Description, Application ID,
        // Version, Branch, Remotes. The Application ID is what gets installed.
        List<SearchHit> hits = new ArrayList<>();
        for (String line : runLines("search", query)) {
            if (line.isBlank()) {
                continue;
            }
            String[] columns = line.split("\t");
            if (columns.length < 3 || columns[0].strip().equalsIgnoreCase("Name")) {
                continue;
            }
            String applicationId = columns[2].strip();
            String description = columns[1].strip();
            if (!applicationId.isEmpty()) {
                hits.add(hit(applicationId, description));
            }
        }
        return hits;
    }

    @Override
    public boolean install(PackageName name) {
        return execSuccess("flatpak", "install", "-y", name.value());
    }
}
