package com.ppm.infrastructure.persistence;

import java.util.ArrayList;
import java.util.List;

/**
 * Serialization DTOs for {@link com.ppm.domain.model.Snapshot}. Kept separate
 * from the domain model so that Jackson annotations / mutability concerns do
 * not leak into the domain. Plain public fields keep the JSON mapping trivial.
 */
public final class SnapshotDto {

    public String name;
    public String createdAt; // ISO-8601 instant
    public String osName;
    public List<PackageDto> packages = new ArrayList<>();

    public static final class PackageDto {
        public String manager;
        public String name;
        public String version;
    }
}
