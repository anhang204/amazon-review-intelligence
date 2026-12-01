package ari.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Kết quả một lần đánh giá: một thí nghiệm, một model, một kiểu chia (cv hoặc holdout).
 * Người D điền {@link #metrics} theo tên cột cố định trong docs/CONTRACTS.md.
 */
public final class EvalResult {

    /** Tên metric chuẩn, cũng là tên cột trong metrics.csv. */
    public static final String MACRO_F1 = "macro_f1";
    public static final String ACCURACY = "accuracy";
    public static final String WEIGHTED_F1 = "weighted_f1";
    public static final String KAPPA = "kappa";
    public static final String ROC_AUC = "roc_auc";
    public static final String TRAIN_MS = "train_ms";
    public static final String PREDICT_MS = "predict_ms";
    public static final String MODEL_BYTES = "model_bytes";

    /** Tên metric theo lớp, ví dụ perClass("f1", "Positive") = "f1_Positive". */
    public static String perClass(String metric, String className) {
        return metric + "_" + className;
    }

    /** Mã thí nghiệm, ví dụ EXP-02. */
    public String experimentId;
    public ModelKind model;
    /** "cv" hoặc "holdout". */
    public String split;
    /** Số fold của cv; 0 với holdout. */
    public int folds;
    public long seed;
    /** Metric theo tên; thứ tự chèn được giữ khi ghi CSV. */
    public final Map<String, Double> metrics = new LinkedHashMap<>();
    /** Confusion matrix theo thứ tự lớp {Positive, NonPositive}; có thể null. */
    public int[][] confusion;
    /** Dự đoán từng dòng, chỉ cần với holdout. */
    public final List<Prediction> predictions = new ArrayList<>();

    public double metric(String name) {
        Double value = metrics.get(name);
        return value == null ? Double.NaN : value;
    }
}
