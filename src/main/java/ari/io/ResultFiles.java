package ari.io;

import ari.AppException;
import ari.ExitCode;
import ari.core.EvalResult;
import ari.core.Pattern;
import ari.core.Prediction;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Ghi metrics.csv, predictions.csv, patterns.csv với cột cố định (docs/CONTRACTS.md).
 * metrics.csv được ghi nối thêm: mỗi lần chạy thêm dòng mới, không xóa kết quả cũ.
 */
public final class ResultFiles {

    /** Cột của metrics.csv theo đúng thứ tự. */
    public static final List<String> METRIC_COLUMNS = Collections.unmodifiableList(Arrays.asList(
            EvalResult.MACRO_F1,
            EvalResult.ACCURACY,
            EvalResult.WEIGHTED_F1,
            EvalResult.KAPPA,
            EvalResult.ROC_AUC,
            EvalResult.perClass("precision", ArffData.POSITIVE),
            EvalResult.perClass("recall", ArffData.POSITIVE),
            EvalResult.perClass("f1", ArffData.POSITIVE),
            EvalResult.perClass("precision", ArffData.NON_POSITIVE),
            EvalResult.perClass("recall", ArffData.NON_POSITIVE),
            EvalResult.perClass("f1", ArffData.NON_POSITIVE),
            EvalResult.TRAIN_MS,
            EvalResult.PREDICT_MS,
            EvalResult.MODEL_BYTES));

    private ResultFiles() {
    }

    public static String metricsHeader() {
        List<String> cols = new ArrayList<>(Arrays.asList("timestamp", "experiment_id", "model", "split", "folds", "seed"));
        cols.addAll(METRIC_COLUMNS);
        cols.add("confusion");
        return String.join(",", cols);
    }

    public static void appendMetrics(Path csv, List<EvalResult> results) {
        try {
            boolean fresh = !Files.exists(csv) || Files.size(csv) == 0;
            try (BufferedWriter w = Files.newBufferedWriter(csv, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                if (fresh) {
                    w.write(metricsHeader());
                    w.newLine();
                }
                String now = Instant.now().toString();
                for (EvalResult r : results) {
                    List<String> cells = new ArrayList<>();
                    cells.add(now);
                    cells.add(nz(r.experimentId));
                    cells.add(r.model == null ? "" : r.model.fileName);
                    cells.add(nz(r.split));
                    cells.add(Integer.toString(r.folds));
                    cells.add(Long.toString(r.seed));
                    for (String col : METRIC_COLUMNS) {
                        cells.add(num(r.metrics.get(col)));
                    }
                    cells.add(confusion(r.confusion));
                    w.write(String.join(",", cells));
                    w.newLine();
                }
            }
        } catch (IOException e) {
            throw new AppException(ExitCode.RUNTIME_ERROR, "Cannot write " + csv, e);
        }
    }

    /** Ghi đè predictions.csv với dự đoán của mọi kết quả truyền vào, cột model phân biệt từng model. */
    public static void writePredictions(Path csv, List<EvalResult> results) {
        try (BufferedWriter w = Files.newBufferedWriter(csv, StandardCharsets.UTF_8)) {
            w.write("model,index,actual,predicted,prob_positive");
            w.newLine();
            for (EvalResult r : results) {
                String model = r.model == null ? "" : r.model.fileName;
                for (Prediction p : r.predictions) {
                    w.write(model + "," + p.index + "," + nz(p.actual) + "," + p.predicted + ","
                            + num(p.probabilityPositive));
                    w.newLine();
                }
            }
        } catch (IOException e) {
            throw new AppException(ExitCode.RUNTIME_ERROR, "Cannot write " + csv, e);
        }
    }

    /**
     * Cột shuffle_ratio để trống ở đây; Người E điền khi chạy baseline xáo trộn (SEQ-03).
     *
     * @param tokenNames số → tên token (ví dụ 3 → PlayStation:POS); null thì in số
     */
    public static void writePatterns(Path csv, List<Pattern> patterns, int userCount, Map<Integer, String> tokenNames) {
        try (BufferedWriter w = Files.newBufferedWriter(csv, StandardCharsets.UTF_8)) {
            w.write("pattern,length,support_abs,support_rel,shuffle_ratio");
            w.newLine();
            for (Pattern p : patterns) {
                List<String> names = new ArrayList<>();
                for (int item : p.items) {
                    String name = tokenNames == null ? null : tokenNames.get(item);
                    names.add(name == null ? Integer.toString(item) : name);
                }
                double rel = userCount == 0 ? 0 : (double) p.support / userCount;
                w.write(String.join(" > ", names) + "," + p.length() + "," + p.support + "," + num(rel) + ",");
                w.newLine();
            }
        } catch (IOException e) {
            throw new AppException(ExitCode.RUNTIME_ERROR, "Cannot write " + csv, e);
        }
    }

    private static String confusion(int[][] m) {
        if (m == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int[] row : m) {
            if (sb.length() > 0) {
                sb.append('|');
            }
            for (int j = 0; j < row.length; j++) {
                if (j > 0) {
                    sb.append(' ');
                }
                sb.append(row[j]);
            }
        }
        return sb.toString();
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private static String num(Double d) {
        if (d == null || d.isNaN()) {
            return "";
        }
        if (d == Math.rint(d) && Math.abs(d) < 1e15) {
            return Long.toString(d.longValue());
        }
        return String.format(Locale.ROOT, "%.6f", d);
    }
}
