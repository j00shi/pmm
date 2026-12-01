package com.ppm.infrastructure.pm.adapter;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageName;
import com.ppm.domain.model.SearchHit;
import com.ppm.infrastructure.pm.AbstractProcessAdapter;
import com.ppm.infrastructure.process.ProcessExecutor;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for Pacman (Arch Linux).
 *
 * <p>Parses {@code pacman -Q}, whose lines are simply {@code name version}.</p>
 */
public final class PacmanAdapter extends AbstractProcessAdapter {

    public PacmanAdapter(ProcessExecutor executor) {
        super(executor, "pacman", "Pacman (Arch)", "pacman");
    }

    @Override
    public List<InstalledPackage> listInstalled() {
        List<InstalledPackage> packages = new ArrayList<>();
        for (String line : runLines("-Q")) {
            List<String> tokens = whitespaceTokens(line);
            if (tokens.size() < 2) {
                continue;
            }
            packages.add(pkg(tokens.get(0), tokens.get(1)));
        }
        return packages;
    }

    @Override
    public List<SearchHit> search(String query) {
        // 'pacman -Ss' prints "repo/name version ..." then an indented description.
        List<String> lines = runLines("-Ss", query);
        List<SearchHit> hits = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int slash = line.indexOf('/');
            if (line.startsWith(" ") || line.startsWith("\t") || slash < 0) {
                continue; // description line
            }
            String afterRepo = line.substring(slash + 1);
            int space = afterRepo.indexOf(' ');
            String name = (space < 0 ? afterRepo : afterRepo.substring(0, space)).strip();
            String description = (i + 1 < lines.size() && lines.get(i + 1).strip().length() > 0
                    && (lines.get(i + 1).startsWith(" ") || lines.get(i + 1).startsWith("\t")))
                    ? lines.get(i + 1).strip()
                    : "";
            if (!name.isEmpty()) {
                hits.add(hit(name, description));
            }
        }
        return hits;
    }

    @Override
    public boolean install(PackageName name) {
        return execSuccess("sudo", "pacman", "-S", "--noconfirm", name.value());
    }
}
