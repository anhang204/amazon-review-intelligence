package ari.config;

import ari.AppException;
import ari.ExitCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigLoaderTest {

    @TempDir
    Path tmp;

    @Test
    void defaultsWhenNoFile() {
        AppConfig c = ConfigLoader.load(null, null);
        assertEquals(42, c.seed);
        assertEquals(1500, c.filter.wordsToKeep);
        assertEquals(400, c.filter.attributesToKeep);
        assertEquals(0.25, c.j48.confidenceFactor, 1e-9);
        assertEquals(100, c.rf.numIterations);
    }

    @Test
    void projectConfigMatchesDefaults() {
        AppConfig file = ConfigLoader.load(Paths.get("config/config.json"), null);
        assertEquals(ConfigLoader.toJson(new AppConfig()), ConfigLoader.toJson(file));
    }

    @Test
    void partialFileKeepsOtherDefaults() throws Exception {
        Path f = write("{\"j48\": {\"minNumObj\": 10}}");
        AppConfig c = ConfigLoader.load(f, null);
        assertEquals(10, c.j48.minNumObj);
        assertEquals(0.25, c.j48.confidenceFactor, 1e-9);
    }

    @Test
    void overridesApplyAfterFile() throws Exception {
        Path f = write("{\"seed\": 7}");
        Map<String, String> o = new LinkedHashMap<>();
        o.put("seed", "99");
        o.put("filter.classBalancer", "true");
        o.put("j48.confidenceFactor", "0.1");
        AppConfig c = ConfigLoader.load(f, o);
        assertEquals(99, c.seed);
        assertTrue(c.filter.classBalancer);
        assertEquals(0.1, c.j48.confidenceFactor, 1e-9);
    }

    @Test
    void unknownOverrideKeyIsBadArguments() {
        Map<String, String> o = new LinkedHashMap<>();
        o.put("j48.confidence", "0.1");
        AppException e = assertThrows(AppException.class, () -> ConfigLoader.load(null, o));
        assertEquals(ExitCode.BAD_ARGUMENTS, e.exitCode());
        assertTrue(e.getMessage().contains("j48.confidence"));
    }

    @Test
    void nonNumericOverrideIsBadArguments() {
        Map<String, String> o = new LinkedHashMap<>();
        o.put("rf.numIterations", "many");
        AppException e = assertThrows(AppException.class, () -> ConfigLoader.load(null, o));
        assertEquals(ExitCode.BAD_ARGUMENTS, e.exitCode());
    }

    @Test
    void unknownKeyInFileIsBadInput() throws Exception {
        Path f = write("{\"j48\": {\"minNumObjs\": 10}}");
        AppException e = assertThrows(AppException.class, () -> ConfigLoader.load(f, null));
        assertEquals(ExitCode.BAD_INPUT, e.exitCode());
    }

    @Test
    void brokenJsonIsBadInput() throws Exception {
        Path f = write("{\"seed\": ");
        AppException e = assertThrows(AppException.class, () -> ConfigLoader.load(f, null));
        assertEquals(ExitCode.BAD_INPUT, e.exitCode());
    }

    @Test
    void absoluteMinSupport() {
        AppConfig.Sequence s = new AppConfig.Sequence();
        s.minSupport = 0.10;
        assertEquals(500, s.absoluteMinSupport(5000));
        assertEquals(1, s.absoluteMinSupport(3));
        s.minSupport = 25;
        assertEquals(25, s.absoluteMinSupport(5000));
    }

    private Path write(String json) throws Exception {
        Path f = tmp.resolve("config.json");
        Files.write(f, json.getBytes(StandardCharsets.UTF_8));
        return f;
    }
}
