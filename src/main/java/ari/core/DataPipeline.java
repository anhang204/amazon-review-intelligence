package ari.core;

import ari.config.AppConfig;

import java.nio.file.Path;

/**
 * Module dữ liệu — chủ sở hữu: Người B.
 *
 * Cài đặt đăng ký qua src/main/resources/META-INF/services/ari.core.DataPipeline.
 */
public interface DataPipeline {

    /**
     * Lượt 1: đọc streaming file raw, đếm review mỗi user, thống kê phân bố rating,
     * độ dài text, bản ghi lỗi. Ghi {@code <outDir>/data/data_profile.json}.
     */
    void profile(Path rawReviews, Path outDir, AppConfig config) throws Exception;

    /**
     * Lượt 2: validate, cleaning, xuất subset CLS (train.arff, test.arff) và subset SEQ
     * (seq_reviews.jsonl đã có platform_group), mỗi subset một manifest.
     * Tên và vị trí file theo docs/CONTRACTS.md.
     */
    void preprocess(Path rawReviews, Path metadata, Path outDir, AppConfig config) throws Exception;
}
