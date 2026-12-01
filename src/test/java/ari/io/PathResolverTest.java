package ari.io;

import ari.AppException;
import ari.ExitCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PathResolverTest {

    @TempDir
    Path tmp;

    @Test
    void relativePathResolvesAgainstWorkingDirectory() throws Exception {
        Path work = Files.createDirectories(tmp.resolve("thu muc co dau cach"));
        PathResolver r = new PathResolver(work);
        assertEquals(work.resolve("data/train.arff"), r.resolve("data/train.arff"));
        assertEquals(work.getParent().resolve("x.arff"), r.resolve("../x.arff"));
    }

    @Test
    void absolutePathIsKept() {
        PathResolver r = new PathResolver(tmp.resolve("a"));
        Path abs = tmp.resolve("other place/file.arff").toAbsolutePath();
        assertEquals(abs.normalize(), r.resolve(abs.toString()));
    }

    @Test
    void missingFileIsBadInput() {
        PathResolver r = new PathResolver(tmp);
        AppException e = assertThrows(AppException.class, () -> r.existingFile("nope.arff", "--train"));
        assertEquals(ExitCode.BAD_INPUT, e.exitCode());
    }

    @Test
    void existingFileWithSpaces() throws Exception {
        Path f = Files.createFile(tmp.resolve("my train.arff"));
        PathResolver r = new PathResolver(tmp);
        assertEquals(f, r.existingFile("my train.arff", "--train"));
    }
}
