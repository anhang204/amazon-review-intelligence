package ari.io;

import ari.AppException;

import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Mọi đường dẫn tương đối được giải theo thư mục đang đứng khi gọi lệnh (user.dir),
 * không theo vị trí của file jar.
 */
public final class PathResolver {

    private final Path workingDir;

    public PathResolver() {
        this(Paths.get(System.getProperty("user.dir")));
    }

    public PathResolver(Path workingDir) {
        this.workingDir = workingDir.toAbsolutePath().normalize();
    }

    public Path resolve(String value) {
        try {
            Path p = Paths.get(value);
            return (p.isAbsolute() ? p : workingDir.resolve(p)).normalize();
        } catch (InvalidPathException e) {
            throw AppException.badArgs("Invalid path: " + value);
        }
    }

    /** Giải đường dẫn và kiểm tra file tồn tại; thiếu file là mã thoát 2. */
    public Path existingFile(String value, String flag) {
        Path p = resolve(value);
        if (!Files.isRegularFile(p)) {
            throw AppException.badInput("File not found for " + flag + ": " + p);
        }
        return p;
    }

    public Path workingDir() {
        return workingDir;
    }
}
