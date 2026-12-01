package com.ppm.cli;

import com.ppm.cli.support.PmmServices;
import com.ppm.cli.support.TablePrinter;
import com.ppm.domain.model.SearchHit;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * {@code pmm search <query>} — search every detected package manager and show
 * which ones offer a matching package.
 */
@Command(
        name = "search",
        description = "Search all detected package managers for a package.",
        mixinStandardHelpOptions = true)
public final class SearchCommand implements Callable<Integer> {

    @Parameters(index = "0", paramLabel = "<query>", description = "Package name to search for.")
    private String query;

    @Override
    public Integer call() {
        PmmServices services = PmmServices.createDefault();

        List<SearchHit> hits;
        try {
            hits = services.searchService().search(query);
        } catch (IllegalArgumentException e) {
            System.err.println("error: " + e.getMessage());
            return 2;
        }

        if (hits.isEmpty()) {
            System.out.printf("No package manager offers a match for '%s'.%n", query);
            return 0;
        }

        List<List<String>> rows = new ArrayList<>();
        for (SearchHit hit : hits) {
            rows.add(List.of(hit.manager().value(), hit.name().value(), truncate(hit.description())));
        }
        TablePrinter.print(System.out, List.of("MANAGER", "PACKAGE", "DESCRIPTION"), rows);
        System.out.printf("%n%d match(es) across managers.%n", hits.size());
        return 0;
    }

    private static String truncate(String description) {
        if (description.length() <= 60) {
            return description;
        }
        return description.substring(0, 57) + "...";
    }
}
