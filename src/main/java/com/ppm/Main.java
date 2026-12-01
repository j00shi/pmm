package com.ppm;

import com.ppm.cli.PmmCommand;
import picocli.CommandLine;

/**
 * Application entry point. Delegates all argument handling to the picocli
 * command tree rooted at {@link PmmCommand}.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new PmmCommand()).execute(args);
        System.exit(exitCode);
    }
}
