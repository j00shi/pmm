package com.ppm.infrastructure.pm.custom;

import java.util.ArrayList;
import java.util.List;

/**
 * User-supplied definition of a package manager PMM does not ship an adapter
 * for (e.g. {@code go}, {@code cargo}, {@code npm}). Loaded from
 * {@code ~/.pmm/custom-pms.json}. Plain public fields keep Jackson mapping
 * trivial (no annotations needed).
 *
 * <p>Output is parsed generically by whitespace columns: {@link #nameIndex} and
 * {@link #versionIndex} select which tokens of each line are the package name
 * and version. {@link #searchArgs} may contain the placeholder {@code {query}}
 * and {@link #installArgs} the placeholder {@code {package}}.</p>
 */
public final class CustomAdapterDefinition {

    public String id;
    public String displayName;
    public String command;
    public List<String> listArgs = new ArrayList<>();
    public List<String> searchArgs = new ArrayList<>();
    public List<String> installArgs = new ArrayList<>();
    public int nameIndex = 0;
    public int versionIndex = 1;
    /** Lines starting with this prefix are skipped (e.g. a header marker). */
    public String skipPrefix = "";
}
