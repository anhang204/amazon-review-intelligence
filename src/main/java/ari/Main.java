package ari;

import ari.cli.Cli;
import ari.io.PathResolver;

/** Điểm vào của datamining.jar. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        int code = new Cli(System.out, System.err, new PathResolver()).execute(args);
        System.exit(code);
    }
}
