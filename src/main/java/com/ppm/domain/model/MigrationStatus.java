package com.ppm.domain.model;

/**
 * Outcome of trying to resolve a source package name into the target package
 * manager's namespace.
 */
public enum MigrationStatus {

    /** An exact-name match exists in the target manager. */
    RESOLVED,

    /** No exact match, but the target offers one or more candidate names. */
    AMBIGUOUS,

    /** The target manager offers nothing matching the source package. */
    UNRESOLVED
}
