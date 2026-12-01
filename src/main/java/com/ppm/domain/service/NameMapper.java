package com.ppm.domain.service;

import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.MigrationItem;
import com.ppm.domain.model.PackageName;
import com.ppm.domain.model.SearchHit;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Domain service that maps a source package onto a target package manager's
 * namespace using the candidates the target returned for a search.
 *
 * <p>Deliberately database-free: resolution is based on what the target manager
 * actually offers. An exact (case-insensitive) name match is taken as resolved;
 * otherwise the candidates are surfaced for the user to verify.</p>
 */
public final class NameMapper {

    /**
     * @param source           the package to migrate
     * @param targetCandidates search hits the target manager returned for the
     *                         source package's name
     */
    public MigrationItem map(InstalledPackage source, List<SearchHit> targetCandidates) {
        String wanted = source.name().value().toLowerCase(Locale.ROOT);

        List<PackageName> candidates = new ArrayList<>();
        for (SearchHit hit : targetCandidates) {
            PackageName candidate = hit.name();
            if (candidate.value().toLowerCase(Locale.ROOT).equals(wanted)) {
                return MigrationItem.resolved(source, candidate);
            }
            candidates.add(candidate);
        }

        if (candidates.isEmpty()) {
            return MigrationItem.unresolved(source);
        }
        return MigrationItem.ambiguous(source, candidates);
    }
}
