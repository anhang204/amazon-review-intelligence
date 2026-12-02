package ari.data;

import com.fasterxml.jackson.databind.JsonNode;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Ánh xạ parent_asin → platform_group từ file metadata (meta_Video_Games.jsonl.gz).
 *
 * TRẠNG THÁI: bảng ánh xạ là ĐỀ XUẤT của B (data/data_sources.md, mục "Đề xuất
 * platform_group"), chờ E chốt trong docs/SEQUENCE_DESIGN.md. Khi E chốt, chỉ sửa
 * {@link #RULES} và {@link #MAPPING_VERSION} trong lớp này.
 *
 * Luật: dựa trên categories[1] (phần tử thứ hai của đường dẫn danh mục); không có
 * metadata, danh mục rỗng hoặc không khớp luật nào → Other.
 */
final class PlatformMapper {

    static final String MAPPING_VERSION = "proposal-2026-12-02 (data/data_sources.md), pending member E";

    static final String OTHER = "Other";
    static final List<String> GROUPS = Collections.unmodifiableList(Arrays.asList(
            "PlayStation", "Xbox", "Nintendo", "PC", "Legacy", "Accessories", OTHER));

    /** categories[1] → platform_group. */
    private static final Map<String, String> RULES = new LinkedHashMap<>();
    static {
        rule("PlayStation", "PlayStation 4", "PlayStation 5", "PlayStation Digital Content");
        rule("Xbox", "Xbox One", "Xbox Series X & S", "Xbox Digital Content");
        rule("Nintendo", "Nintendo Switch");
        rule("PC", "PC", "Mac", "Virtual Reality");
        rule("Legacy", "Legacy Systems");
        rule("Accessories", "Video Games Accessories");
    }

    private static void rule(String group, String... level2) {
        for (String c : level2) {
            RULES.put(c, group);
        }
    }

    private final Map<String, String> byParentAsin = new HashMap<>();
    private JsonlReader.Stats metaStats;

    private PlatformMapper() {
    }

    /**
     * Đọc toàn bộ metadata (khoảng 137 nghìn dòng; chỉ giữ parent_asin → nhóm).
     * parent_asin xuất hiện nhiều lần thì giữ dòng đầu.
     */
    static PlatformMapper load(Path metadata, Consumer<String> errorLog) {
        PlatformMapper p = new PlatformMapper();
        p.metaStats = new JsonlReader(errorLog).read(metadata, (m, line) -> {
            JsonNode asin = m.get("parent_asin");
            if (asin != null && asin.isTextual()) {
                p.byParentAsin.putIfAbsent(asin.asText(), groupOf(m.get("categories")));
            }
        });
        return p;
    }

    /** Nhóm của một mảng categories; null hoặc không khớp → Other. */
    static String groupOf(JsonNode categories) {
        if (categories == null || !categories.isArray() || categories.size() < 2
                || !categories.get(1).isTextual()) {
            return OTHER;
        }
        return RULES.getOrDefault(categories.get(1).asText(), OTHER);
    }

    String group(String parentAsin) {
        return byParentAsin.getOrDefault(parentAsin, OTHER);
    }

    boolean hasMetadata(String parentAsin) {
        return byParentAsin.containsKey(parentAsin);
    }

    int products() {
        return byParentAsin.size();
    }

    JsonlReader.Stats metaStats() {
        return metaStats;
    }
}
