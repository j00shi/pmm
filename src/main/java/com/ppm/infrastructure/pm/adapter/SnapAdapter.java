package com.ppm.infrastructure.pm.adapter;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageName;
import com.ppm.domain.model.SearchHit;
import com.ppm.infrastructure.pm.AbstractProcessAdapter;
import com.ppm.infrastructure.process.ProcessExecutor;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for Snap (Linux).
 *
 * <p>Parses {@code snap list}, a whitespace-aligned table whose first line is a
 * {@code Name Version Rev ...} header; data rows start with the snap name and
 * its version in the first two columns.</p>
 */
public final class SnapAdapter extends AbstractProcessAdapter {

    public SnapAdapter(ProcessExecutor executor) {
        super(executor, "snap", "Snap", "snap");
    }

    @Override
    public List<InstalledPackage> listInstalled() {
        List<InstalledPackage> packages = new ArrayList<>();
        for (String line : runLines("list")) {
            List<String> tokens = whitespaceTokens(line);
            if (tokens.size() < 2 || tokens.get(0).equals("Name")) {
                continue; // skip header and malformed rows
            }
            packages.add(pkg(tokens.get(0), tokens.get(1)));
        }
        return packages;
    }

    @Override
    public List<SearchHit> search(String query) {
        // 'snap find' columns: Name Version Publisher Notes Summary (summary last).
        List<SearchHit> hits = new ArrayList<>();
        for (String line : runLines("find", query)) {
            List<String> tokens = whitespaceTokens(line);
            if (tokens.size() < 2 || tokens.get(0).equals("Name")) {
                continue;
            }
            String name = tokens.get(0);
            String description = tokens.size() > 4 ? String.join(" ", tokens.subList(4, tokens.size())) : "";
            hits.add(hit(name, description));
        }
        return hits;
    }

    @Override
    public boolean install(PackageName name) {
        return execSuccess("sudo", "snap", "install", name.value());
    }
}
