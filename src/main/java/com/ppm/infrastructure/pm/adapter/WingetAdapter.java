package com.ppm.infrastructure.pm.adapter;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageName;
import com.ppm.domain.model.SearchHit;
import com.ppm.infrastructure.pm.AbstractProcessAdapter;
import com.ppm.infrastructure.process.ProcessExecutor;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for winget (Windows Package Manager).
 *
 * <p>{@code winget list} and {@code winget search} both print a fixed-width
 * table:</p>
 * <pre>
 * Name                 Id                      Version      Available    Source
 * ----------------------------------------------------------------------------
 * Git                  Git.Git                 2.43.0       2.44.0       winget
 * </pre>
 * <p>Columns are aligned by position, not delimited, so parsing uses the
 * header's column offsets rather than splitting on whitespace (package names
 * contain spaces). The shared {@link #parseTable(List)} keeps the list/search
 * parsing DRY.</p>
 */
public final class WingetAdapter extends AbstractProcessAdapter {

    public WingetAdapter(ProcessExecutor executor) {
        super(executor, "winget", "winget (Windows)", "winget");
    }

    /** One parsed table row: a package name and (when present) its version. */
    private record Row(String name, String version) {
    }

    @Override
    public List<InstalledPackage> listInstalled() {
        List<InstalledPackage> packages = new ArrayList<>();
        for (Row row : parseTable(runLines("list"))) {
            packages.add(pkg(row.name(), row.version().isEmpty() ? "unknown" : row.version()));
        }
        return packages;
    }

    @Override
    public List<SearchHit> search(String query) {
        List<SearchHit> hits = new ArrayList<>();
        for (Row row : parseTable(runLines("search", query))) {
            hits.add(hit(row.name(), ""));
        }
        return hits;
    }

    @Override
    public boolean install(PackageName name) {
        return execSuccess("winget", "install", "--silent",
                "--accept-package-agreements", "--accept-source-agreements", name.value());
    }

    private static List<Row> parseTable(List<String> lines) {
        int headerIndex = findHeader(lines);
        if (headerIndex < 0) {
            return List.of();
        }
        String header = lines.get(headerIndex);
        int nameStart = header.indexOf("Name");
        int idStart = header.indexOf("Id");
        int versionStart = header.indexOf("Version");
        int versionEnd = nextColumnStart(header, versionStart);

        List<Row> rows = new ArrayList<>();
        for (int i = headerIndex + 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank() || line.startsWith("-")) {
                continue; // dashed separator / blank line
            }
            String name = slice(line, nameStart, idStart);
            String version = versionStart >= 0 ? slice(line, versionStart, versionEnd) : "";
            if (!name.isEmpty()) {
                rows.add(new Row(name, version));
            }
        }
        return rows;
    }

    private static int findHeader(List<String> lines) {
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.contains("Name") && line.contains("Id") && line.contains("Version")) {
                return i;
            }
        }
        return -1;
    }

    /** Start offset of the first column that follows {@code Version}. */
    private static int nextColumnStart(String header, int versionStart) {
        int best = header.length();
        for (String column : List.of("Available", "Source", "Match")) {
            int at = header.indexOf(column);
            if (at > versionStart && at < best) {
                best = at;
            }
        }
        return best;
    }

    /** Substring that tolerates lines shorter than the column offsets. */
    private static String slice(String line, int from, int to) {
        if (from < 0 || from >= line.length()) {
            return "";
        }
        int end = Math.min(to, line.length());
        return line.substring(from, end).strip();
    }
}
