package com.ppm.application;

/**
 * Thrown when a snapshot is requested by name but does not exist.
 */
public class SnapshotNotFoundException extends RuntimeException {

    public SnapshotNotFoundException(String name) {
        super("No snapshot named '" + name + "'");
    }
}
