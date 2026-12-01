package com.ppm.infrastructure.pm.adapter;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageName;
import com.ppm.domain.model.SearchHit;
import com.ppm.infrastructure.pm.AbstractProcessAdapter;
import com.ppm.infrastructure.process.ProcessExecutor;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Adapter for DNF (Fedora/RHEL).
 *
 * <p>Parses {@code dnf list --installed}, whose lines look like
 * {@code git.x86_64   2.43.0-1.fc39   @updates}. The architecture suffix is
 * stripped from the package name, and the version is the second column.</p>
 */
public final class DnfAdapter extends AbstractProcessAdapter {

    /** Known RPM architecture suffixes stripped from {@code name.arch}. */
    private static final Set<String> ARCH_SUFFIXES = Set.of(
            "x86_64", "noarch", "aarch64", "i686", "armv7hl", "s390x", "ppc64le", "src");

    public DnfAdapter(ProcessExecutor executor) {
        super(executor, "dnf", "DNF (Fedora)", "dnf");
    }

    @Override
    public List<InstalledPackage> listInstalled() {
        List<InstalledPackage> packages = new ArrayList<>();
        for (String line : runLines("list", "--installed")) {
            List<String> tokens = whitespaceTokens(line);
            if (tokens.size() < 2) {
                continue;
            }
            String nameArch = tokens.get(0);
            if (nameArch.equalsIgnoreCase("Installed")) {
                continue; // "Installed Packages" header
            }
            packages.add(pkg(stripArch(nameArch), tokens.get(1)));
        }
        return packages;
    }

    @Override
    public List<SearchHit> search(String query) {
        // 'dnf search' prints "name.arch : description"; "====" lines are headers.
        List<SearchHit> hits = new ArrayList<>();
        for (String line : runLines("search", query)) {
            int colon = line.indexOf(" : ");
            if (colon < 0 || line.startsWith("=")) {
                continue;
            }
            String nameArch = line.substring(0, colon).strip();
            String description = line.substring(colon + 3).strip();
            hits.add(hit(stripArch(nameArch), description));
        }
        return hits;
    }

    @Override
    public boolean install(PackageName name) {
        return execSuccess("sudo", "dnf", "install", "-y", name.value());
    }

    private static String stripArch(String nameArch) {
        int lastDot = nameArch.lastIndexOf('.');
        if (lastDot > 0 && ARCH_SUFFIXES.contains(nameArch.substring(lastDot + 1))) {
            return nameArch.substring(0, lastDot);
        }
        return nameArch;
    }
}
