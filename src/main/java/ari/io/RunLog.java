package ari.io;

import ari.config.AppConfig;
import ari.config.ConfigLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

/**
 * Ghi output/logs/run.log (nối thêm) và output/logs/config.used.json (cấu hình thực dùng
 * của lần chạy gần nhất), kèm thông tin môi trường để báo cáo runtime đúng cách.
 */
public final class RunLog {

    private final Path logFile;

    public RunLog(OutputLayout layout) {
        this.logFile = layout.logs().resolve("run.log");
    }

    public void start(String[] args, AppConfig config, Path configUsed) {
        line("==== " + Instant.now() + " ====");
        line("command: " + String.join(" ", args));
        line("environment: " + environment());
        line("config: " + configUsed);
        try {
            Files.write(configUsed, ConfigLoader.toJson(config).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            line("WARN cannot write " + configUsed + ": " + e.getMessage());
        }
    }

    public void line(String text) {
        try {
            Files.write(logFile, (text + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
            // Log chỉ để tham khảo; không làm hỏng lần chạy vì không ghi được log.
        }
    }

    public static String environment() {
        Runtime rt = Runtime.getRuntime();
        return "java=" + System.getProperty("java.version")
                + " (" + System.getProperty("java.vendor") + ")"
                + ", weka=" + weka.core.Version.VERSION
                + ", os=" + System.getProperty("os.name") + " " + System.getProperty("os.arch")
                + ", cpus=" + rt.availableProcessors()
                + ", maxHeapMB=" + rt.maxMemory() / (1024 * 1024);
    }
}
