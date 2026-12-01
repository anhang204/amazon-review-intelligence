package ari.config;

import ari.AppException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Đọc config.json bằng Jackson rồi áp các cờ ghi đè từ dòng lệnh.
 *
 * Ghi đè có dạng "khóa.con=giá trị", ví dụ {@code j48.confidenceFactor=0.1} hoặc
 * {@code filter.classBalancer=true}. Khóa không tồn tại trong {@link AppConfig} bị từ chối
 * để bắt lỗi gõ sai tên tham số.
 */
public final class ConfigLoader {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(SerializationFeature.INDENT_OUTPUT);

    private ConfigLoader() {
    }

    /**
     * @param file      config.json; null thì dùng giá trị mặc định của {@link AppConfig}
     * @param overrides các cặp khóa=giá trị từ dòng lệnh, áp theo thứ tự
     */
    public static AppConfig load(Path file, Map<String, String> overrides) {
        ObjectNode tree;
        if (file == null) {
            tree = MAPPER.valueToTree(new AppConfig());
        } else {
            if (!Files.isRegularFile(file)) {
                throw AppException.badInput("Config file not found: " + file);
            }
            try {
                JsonNode node = MAPPER.readTree(file.toFile());
                if (!(node instanceof ObjectNode)) {
                    throw AppException.badInput("Config file must be a JSON object: " + file);
                }
                // Gộp lên mặc định để file chỉ cần ghi các khóa muốn đổi.
                tree = MAPPER.valueToTree(new AppConfig());
                merge(tree, (ObjectNode) node);
            } catch (JsonProcessingException e) {
                throw AppException.badInput("Config file is not valid JSON: " + file
                        + " (line " + e.getLocation().getLineNr() + ")");
            } catch (IOException e) {
                throw AppException.badInput("Cannot read config file: " + file + " (" + e.getMessage() + ")");
            }
        }

        if (overrides != null) {
            for (Map.Entry<String, String> entry : overrides.entrySet()) {
                applyOverride(tree, entry.getKey(), entry.getValue());
            }
        }

        try {
            return MAPPER.treeToValue(tree, AppConfig.class);
        } catch (JsonProcessingException e) {
            String where = file == null ? "config" : file.toString();
            throw AppException.badInput("Invalid config in " + where + ": " + e.getOriginalMessage());
        }
    }

    /** JSON của cấu hình thực dùng, ghi vào output/logs/config.used.json. */
    public static String toJson(AppConfig config) {
        try {
            return MAPPER.writeValueAsString(config);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void merge(ObjectNode target, ObjectNode source) {
        source.fieldNames().forEachRemaining(name -> {
            JsonNode existing = target.get(name);
            JsonNode incoming = source.get(name);
            if (existing instanceof ObjectNode && incoming instanceof ObjectNode) {
                merge((ObjectNode) existing, (ObjectNode) incoming);
            } else {
                target.set(name, incoming);
            }
        });
    }

    private static void applyOverride(ObjectNode root, String key, String rawValue) {
        String[] parts = key.split("\\.");
        ObjectNode parent = root;
        for (int i = 0; i < parts.length - 1; i++) {
            JsonNode child = parent.get(parts[i]);
            if (!(child instanceof ObjectNode)) {
                throw AppException.badArgs("Unknown config key: " + key);
            }
            parent = (ObjectNode) child;
        }
        String leaf = parts[parts.length - 1];
        JsonNode current = parent.get(leaf);
        if (current == null || current.isObject()) {
            throw AppException.badArgs("Unknown config key: " + key);
        }
        parent.set(leaf, parseValue(key, rawValue, current));
    }

    private static JsonNode parseValue(String key, String raw, JsonNode current) {
        try {
            if (current.isBoolean()) {
                if (!raw.equalsIgnoreCase("true") && !raw.equalsIgnoreCase("false")) {
                    throw AppException.badArgs("Value of " + key + " must be true or false, got: " + raw);
                }
                return MAPPER.getNodeFactory().booleanNode(Boolean.parseBoolean(raw));
            }
            if (current.isIntegralNumber()) {
                return MAPPER.getNodeFactory().numberNode(Long.parseLong(raw));
            }
            if (current.isNumber()) {
                return MAPPER.getNodeFactory().numberNode(Double.parseDouble(raw));
            }
            return MAPPER.getNodeFactory().textNode(raw);
        } catch (NumberFormatException e) {
            throw AppException.badArgs("Value of " + key + " must be a number, got: " + raw);
        }
    }
}
