package com.ppm.application;

import com.ppm.domain.model.DiffResult;
import com.ppm.domain.model.InstalledPackage;
import com.ppm.domain.model.PackageCoordinate;
import com.ppm.domain.model.PackageVersion;
import com.ppm.domain.model.Snapshot;
import com.ppm.domain.model.VersionChange;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Domain-facing application service that compares two snapshots by package
 * {@link PackageCoordinate}, classifying each coordinate as missing, added, or
 * version-changed.
 */
public final class DiffService {

    public DiffResult diff(Snapshot source, Snapshot target) {
        Map<PackageCoordinate, PackageVersion> sourceIndex = index(source);
        Map<PackageCoordinate, PackageVersion> targetIndex = index(target);

        List<InstalledPackage> missing = new ArrayList<>();
        List<VersionChange> changed = new ArrayList<>();
        for (Map.Entry<PackageCoordinate, PackageVersion> entry : sourceIndex.entrySet()) {
            PackageVersion targetVersion = targetIndex.get(entry.getKey());
            if (targetVersion == null) {
                missing.add(new InstalledPackage(entry.getKey(), entry.getValue()));
            } else if (!targetVersion.equals(entry.getValue())) {
                changed.add(new VersionChange(entry.getKey(), entry.getValue(), targetVersion));
            }
        }

        List<InstalledPackage> added = new ArrayList<>();
        for (Map.Entry<PackageCoordinate, PackageVersion> entry : targetIndex.entrySet()) {
            if (!sourceIndex.containsKey(entry.getKey())) {
                added.add(new InstalledPackage(entry.getKey(), entry.getValue()));
            }
        }

        return new DiffResult(missing, added, changed);
    }

    private static Map<PackageCoordinate, PackageVersion> index(Snapshot snapshot) {
        Map<PackageCoordinate, PackageVersion> index = new LinkedHashMap<>();
        for (InstalledPackage pkg : snapshot.packages()) {
            index.put(pkg.coordinate(), pkg.version());
        }
        return index;
    }
}
