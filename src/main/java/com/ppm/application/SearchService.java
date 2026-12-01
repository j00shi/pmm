package com.ppm.application;

import com.ppm.domain.model.SearchHit;
import com.ppm.infrastructure.pm.PackageManagerAdapter;
import com.ppm.infrastructure.pm.PackageManagerRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Application service answering "where can I find package X?" by querying every
 * available package manager and aggregating their results.
 */
public final class SearchService {

    private final PackageManagerRegistry registry;

    public SearchService(PackageManagerRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
    }

    public List<SearchHit> search(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("search query must not be blank");
        }
        List<SearchHit> hits = new ArrayList<>();
        for (PackageManagerAdapter adapter : registry.available()) {
            hits.addAll(adapter.search(query));
        }
        return hits;
    }
}
