package ari.core;

import ari.config.AppConfig;
import weka.core.Instances;

import java.nio.file.Path;
import java.util.List;

/**
 * Một model của Module A — chủ sở hữu: Người C (J48) và Người D (Random Forest).
 *
 * Mỗi cài đặt có constructor không tham số và đăng ký qua
 * META-INF/services/ari.core.ReviewClassifier. CLI tìm cài đặt theo {@link #kind()}.
 */
public interface ReviewClassifier {

    ModelKind kind();

    /** Gọi một lần ngay sau khi tạo, trước train/load. */
    void configure(AppConfig config);

    /** Train trên dữ liệu đã đặt class index là thuộc tính cuối. */
    void train(Instances train) throws Exception;

    /** Dự đoán từng dòng; nhãn thật lấy từ dữ liệu nếu có. */
    List<Prediction> predict(Instances data) throws Exception;

    /** Ghi cả FilteredClassifier (kèm từ điển) bằng SerializationHelper.write. */
    void save(Path file) throws Exception;

    void load(Path file) throws Exception;
}
