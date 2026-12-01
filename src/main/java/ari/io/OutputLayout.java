package ari.io;

import ari.AppException;
import ari.core.ModelKind;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Cấu trúc thư mục output cố định (Thiết kế kỹ thuật, mục 6). */
public final class OutputLayout {

    public final Path root;

    public OutputLayout(Path root) {
        this.root = root;
    }

    public Path models() {
        return dir("models");
    }

    public Path model(ModelKind kind) {
        return models().resolve(kind.fileName);
    }

    public Path classification() {
        return dir("classification");
    }

    public Path metricsCsv() {
        return classification().resolve("metrics.csv");
    }

    public Path predictionsCsv() {
        return classification().resolve("predictions.csv");
    }

    public Path sequence() {
        return dir("sequence");
    }

    public Path patternsCsv() {
        return sequence().resolve("patterns.csv");
    }

    public Path data() {
        return dir("data");
    }

    public Path logs() {
        return dir("logs");
    }

    private Path dir(String name) {
        Path p = root.resolve(name);
        try {
            Files.createDirectories(p);
        } catch (IOException e) {
            throw new AppException(ari.ExitCode.RUNTIME_ERROR, "Cannot create output directory: " + p, e);
        }
        return p;
    }
}
