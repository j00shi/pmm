package com.ppm.cli.support;

import java.io.PrintStream;
import java.util.List;

/**
 * Minimal fixed-width table renderer for CLI output. Columns are sized to the
 * widest cell (header or value) and left-aligned.
 */
public final class TablePrinter {

    private TablePrinter() {
    }

    public static void print(PrintStream out, List<String> headers, List<List<String>> rows) {
        int columns = headers.size();
        int[] widths = new int[columns];
        for (int c = 0; c < columns; c++) {
            widths[c] = headers.get(c).length();
        }
        for (List<String> row : rows) {
            for (int c = 0; c < columns; c++) {
                widths[c] = Math.max(widths[c], cell(row, c).length());
            }
        }

        out.println(formatRow(headers, widths));
        out.println(separator(widths));
        for (List<String> row : rows) {
            out.println(formatRow(row, widths));
        }
    }

    private static String formatRow(List<String> row, int[] widths) {
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < widths.length; c++) {
            if (c > 0) {
                sb.append("  ");
            }
            String value = cell(row, c);
            sb.append(value);
            sb.append(" ".repeat(widths[c] - value.length()));
        }
        return sb.toString().stripTrailing();
    }

    private static String separator(int[] widths) {
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < widths.length; c++) {
            if (c > 0) {
                sb.append("  ");
            }
            sb.append("-".repeat(widths[c]));
        }
        return sb.toString();
    }

    private static String cell(List<String> row, int column) {
        return column < row.size() && row.get(column) != null ? row.get(column) : "";
    }
}
