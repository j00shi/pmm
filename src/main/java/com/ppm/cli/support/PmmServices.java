package com.ppm.cli.support;

import com.ppm.application.DiffService;
import com.ppm.application.MigrationService;
import com.ppm.application.PackageQueryService;
import com.ppm.application.ScanService;
import com.ppm.application.SearchService;
import com.ppm.application.SnapshotService;
import com.ppm.domain.repository.SnapshotRepository;
import com.ppm.domain.service.DuplicateDetector;
import com.ppm.domain.service.NameMapper;
import com.ppm.infrastructure.persistence.JsonSnapshotRepository;
import com.ppm.infrastructure.persistence.PmmPaths;
import com.ppm.infrastructure.pm.PackageManagerAdapter;
import com.ppm.infrastructure.pm.PackageManagerRegistry;
import com.ppm.infrastructure.pm.custom.CustomAdapterLoader;
import com.ppm.infrastructure.process.DefaultProcessExecutor;
import com.ppm.infrastructure.process.ProcessExecutor;

import java.util.ArrayList;
import java.util.List;

/**
 * Composition root for the CLI: wires the concrete infrastructure to the
 * application services. Keeping all construction here means the picocli
 * commands stay free of {@code new} calls for infrastructure and the wiring is
 * described in exactly one place.
 */
public final class PmmServices {

    private final PackageManagerRegistry registry;
    private final SnapshotRepository snapshotRepository;
    private final PackageQueryService queryService;
    private final ScanService scanService;
    private final SnapshotService snapshotService;
    private final DiffService diffService;
    private final SearchService searchService;
    private final DuplicateDetector duplicateDetector;
    private final MigrationService migrationService;

    private PmmServices(PackageManagerRegistry registry,
                        SnapshotRepository snapshotRepository,
                        PackageQueryService queryService,
                        ScanService scanService,
                        SnapshotService snapshotService,
                        DiffService diffService,
                        SearchService searchService,
                        DuplicateDetector duplicateDetector,
                        MigrationService migrationService) {
        this.registry = registry;
        this.snapshotRepository = snapshotRepository;
        this.queryService = queryService;
        this.scanService = scanService;
        this.snapshotService = snapshotService;
        this.diffService = diffService;
        this.searchService = searchService;
        this.duplicateDetector = duplicateDetector;
        this.migrationService = migrationService;
    }

    /** Build the default production wiring. */
    public static PmmServices createDefault() {
        ProcessExecutor executor = new DefaultProcessExecutor();

        List<PackageManagerAdapter> adapters = new ArrayList<>(
                PackageManagerRegistry.builtinAdapters(executor));
        adapters.addAll(new CustomAdapterLoader().load(PmmPaths.customManagersFile(), executor));
        PackageManagerRegistry registry = new PackageManagerRegistry(adapters);

        SnapshotRepository repository = JsonSnapshotRepository.userDefault();
        PackageQueryService queryService = new PackageQueryService(registry);
        ScanService scanService = new ScanService(queryService, repository);
        SnapshotService snapshotService = new SnapshotService(repository, scanService);
        DiffService diffService = new DiffService();
        SearchService searchService = new SearchService(registry);
        DuplicateDetector duplicateDetector = new DuplicateDetector();
        MigrationService migrationService = new MigrationService(queryService, new NameMapper());
        return new PmmServices(registry, repository, queryService, scanService,
                snapshotService, diffService, searchService, duplicateDetector, migrationService);
    }

    public PackageManagerRegistry registry() {
        return registry;
    }

    public SnapshotRepository snapshotRepository() {
        return snapshotRepository;
    }

    public PackageQueryService queryService() {
        return queryService;
    }

    public ScanService scanService() {
        return scanService;
    }

    public SnapshotService snapshotService() {
        return snapshotService;
    }

    public DiffService diffService() {
        return diffService;
    }

    public SearchService searchService() {
        return searchService;
    }

    public DuplicateDetector duplicateDetector() {
        return duplicateDetector;
    }

    public MigrationService migrationService() {
        return migrationService;
    }
}
