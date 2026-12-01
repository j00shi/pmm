package com.ppm.infrastructure.pm.custom;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageName;
import com.ppm.domain.model.SearchHit;
import com.ppm.infrastructure.pm.AbstractProcessAdapter;
import com.ppm.infrastructure.process.ProcessExecutor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A {@link com.ppm.infrastructure.pm.PackageManagerAdapter} driven entirely by a
 * {@link CustomAdapterDefinition}. Output is parsed by whitespace-column index,
 * which covers the common "one package per line" managers (go, cargo, npm, ...).
 */
public final class ConfigurableAdapter extends AbstractProcessAdapter {

    private static final String QUERY_PLACEHOLDER = "{query}";
    private static final String PACKAGE_PLACEHOLDER = "{package}";

    private final CustomAdapterDefinition definition;

    public ConfigurableAdapter(ProcessExecutor executor, CustomAdapterDefinition definition) {
        super(executor, definition.id, displayNameOf(definition), definition.command);
        this.definition = definition;
    }

    private static String displayNameOf(CustomAdapterDefinition definition) {
        Objects.requireNonNull(definition, "definition must not be null");
        return (definition.displayName == null || definition.displayName.isBlank())
                ? definition.id
                : definition.displayName;
    }

    @Override
    public List<InstalledPackage> listInstalled() {
        List<InstalledPackage> packages = new ArrayList<>();
        for (String line : runLines(toArray(definition.listArgs))) {
            if (skip(line)) {
                continue;
            }
            List<String> tokens = whitespaceTokens(line);
            String name = columnValue(tokens, definition.nameIndex);
            if (name == null) {
                continue;
            }
            String version = columnValue(tokens, definition.versionIndex);
            packages.add(pkg(name, version == null ? "unknown" : version));
        }
        return packages;
    }

    @Override
    public List<SearchHit> search(String query) {
        List<SearchHit> hits = new ArrayList<>();
        for (String line : runLines(substitute(definition.searchArgs, QUERY_PLACEHOLDER, query))) {
            if (skip(line)) {
                continue;
            }
            String name = columnValue(whitespaceTokens(line), definition.nameIndex);
            if (name != null) {
                hits.add(hit(name, ""));
            }
        }
        return hits;
    }

    @Override
    public boolean install(PackageName name) {
        String[] args = substitute(definition.installArgs, PACKAGE_PLACEHOLDER, name.value());
        return run(args).isSuccess();
    }

    private boolean skip(String line) {
        if (line.isBlank()) {
            return true;
        }
        return !definition.skipPrefix.isEmpty() && line.strip().startsWith(definition.skipPrefix);
    }

    private static String columnValue(List<String> tokens, int index) {
        return (index >= 0 && index < tokens.size()) ? tokens.get(index) : null;
    }

    private static String[] substitute(List<String> args, String placeholder, String value) {
        List<String> result = new ArrayList<>();
        for (String arg : args) {
            result.add(arg.replace(placeholder, value));
        }
        return result.toArray(new String[0]);
    }

    private static String[] toArray(List<String> args) {
        return args.toArray(new String[0]);
    }
}
