package com.ppm.infrastructure.pm.adapter;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageName;
import com.ppm.domain.model.SearchHit;
import com.ppm.infrastructure.pm.AbstractProcessAdapter;
import com.ppm.infrastructure.process.ProcessExecutor;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for APT (Debian/Ubuntu).
 *
 * <p>Parses {@code apt list --installed}, whose lines look like
 * {@code git/now 1:2.39.2-1.1 arm64 [installed,local]}: the package name
 * precedes the first {@code /}, and the version is the second whitespace
 * field.</p>
 */
public final class AptAdapter extends AbstractProcessAdapter {

    public AptAdapter(ProcessExecutor executor) {
        super(executor, "apt", "APT (Debian/Ubuntu)", "apt");
    }

    @Override
    public List<InstalledPackage> listInstalled() {
        List<InstalledPackage> packages = new ArrayList<>();
        for (String line : runLines("list", "--installed")) {
            int slash = line.indexOf('/');
            if (slash <= 0) {
                continue; // skip "Listing..." header and blank lines
            }
            List<String> tokens = whitespaceTokens(line);
            if (tokens.size() < 2) {
                continue;
            }
            String name = line.substring(0, slash).strip();
            String version = tokens.get(1);
            packages.add(pkg(name, version));
        }
        return packages;
    }

    @Override
    public List<SearchHit> search(String query) {
        // 'apt search' prints "name/suite version arch [..]" lines, each
        // followed by an indented description line.
        List<String> lines = runLines("search", query);
        List<SearchHit> hits = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int slash = line.indexOf('/');
            if (line.startsWith(" ") || slash <= 0) {
                continue; // description line or non-result header
            }
            String name = line.substring(0, slash).strip();
            String description = (i + 1 < lines.size() && lines.get(i + 1).startsWith(" "))
                    ? lines.get(i + 1).strip()
                    : "";
            hits.add(hit(name, description));
        }
        return hits;
    }

    @Override
    public boolean install(PackageName name) {
        return execSuccess("sudo", "apt-get", "install", "-y", name.value());
    }
}
