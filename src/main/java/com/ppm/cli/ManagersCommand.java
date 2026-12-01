package com.ppm.cli;

import com.ppm.cli.support.PmmServices;
import com.ppm.cli.support.TablePrinter;
import com.ppm.infrastructure.pm.PackageManagerAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import picocli.CommandLine.Command;

/**
 * {@code pmm managers} — list every package manager PMM knows about (built-in
 * and user-defined) and whether it is available on this system.
 */
@Command(
        name = "managers",
        description = "List known package managers and their availability.",
        mixinStandardHelpOptions = true)
public final class ManagersCommand implements Callable<Integer> {

    @Override
    public Integer call() {
        PmmServices services = PmmServices.createDefault();

        List<List<String>> rows = new ArrayList<>();
        for (PackageManagerAdapter adapter : services.registry().all()) {
            rows.add(List.of(
                    adapter.id().value(),
                    adapter.displayName(),
                    adapter.isAvailable() ? "available" : "-"));
        }
        TablePrinter.print(System.out, List.of("ID", "NAME", "STATUS"), rows);
        return 0;
    }
}
