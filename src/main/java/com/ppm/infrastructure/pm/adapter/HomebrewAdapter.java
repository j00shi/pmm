package com.ppm.infrastructure.pm.adapter;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageName;
import com.ppm.domain.model.SearchHit;
import com.ppm.infrastructure.pm.AbstractProcessAdapter;
import com.ppm.infrastructure.process.ProcessExecutor;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for Homebrew (macOS/Linux).
 *
 * <p>Parses {@code brew list --versions}, whose lines look like
 * {@code git 2.43.0} or {@code python@3.11 3.11.5 3.11.4} (name followed by one
 * or more installed versions).</p>
 */
public final class HomebrewAdapter extends AbstractProcessAdapter {

    public HomebrewAdapter(ProcessExecutor executor) {
        super(executor, "brew", "Homebrew", "brew");
    }

    @Override
    public List<InstalledPackage> listInstalled() {
        List<InstalledPackage> packages = new ArrayList<>();
        for (String line : runLines("list", "--versions")) {
            List<String> tokens = whitespaceTokens(line);
            if (tokens.isEmpty()) {
                continue;
            }
            String name = tokens.get(0);
            String version = tokens.size() > 1 ? tokens.get(1) : "unknown";
            packages.add(pkg(name, version));
        }
        return packages;
    }

    @Override
    public List<SearchHit> search(String query) {
        List<SearchHit> hits = new ArrayList<>();
        for (String line : runLines("search", query)) {
            String name = line.strip();
            if (name.isEmpty() || name.startsWith("==>")) {
                continue; // skip section headers like "==> Formulae"
            }
            hits.add(hit(name, ""));
        }
        return hits;
    }

    @Override
    public boolean install(PackageName name) {
        return execSuccess("brew", "install", name.value());
    }
}
