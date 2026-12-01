package com.ppm.cli.support;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TablePrinterTest {

    @Test
    void columnsAreAlignedToWidestCell() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);

        TablePrinter.print(out,
                List.of("MANAGER", "PACKAGE"),
                List.of(
                        List.of("brew", "git"),
                        List.of("flatpak", "org.gimp.GIMP")));

        List<String> lines = buffer.toString(StandardCharsets.UTF_8).lines().toList();
        assertEquals("MANAGER  PACKAGE", lines.get(0));
        assertTrue(lines.get(1).startsWith("-------"));
        // "brew" is padded to the width of "flatpak" (7 chars) + 2 spaces.
        assertEquals("brew     git", lines.get(2));
        assertEquals("flatpak  org.gimp.GIMP", lines.get(3));
    }
}
