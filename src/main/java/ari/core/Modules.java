package ari.core;

import ari.AppException;
import ari.ExitCode;
import ari.config.AppConfig;

import java.util.Iterator;
import java.util.ServiceLoader;

/**
 * Tìm cài đặt của từng module qua {@link ServiceLoader}.
 *
 * Mỗi thành viên tự thêm dòng tên lớp của mình vào file
 * src/main/resources/META-INF/services/&lt;tên interface&gt;, nên không ai phải sửa file
 * chung khi gộp code. Thiếu cài đặt thì CLI báo rõ module nào, ai phụ trách, mã thoát 3.
 */
public final class Modules {

    private Modules() {
    }

    public static DataPipeline dataPipeline() {
        return first(DataPipeline.class, "DataPipeline", "member B");
    }

    public static PipelineFactory pipelineFactory() {
        return first(PipelineFactory.class, "PipelineFactory", "member C");
    }

    public static Evaluator evaluator(AppConfig config) {
        Evaluator evaluator = first(Evaluator.class, "Evaluator", "member D");
        evaluator.configure(config);
        return evaluator;
    }

    public static SequenceMiner sequenceMiner() {
        return first(SequenceMiner.class, "SequenceMiner", "member E");
    }

    /** Một instance mới, đã configure, của model cần dùng. */
    public static ReviewClassifier classifier(ModelKind kind, AppConfig config) {
        for (ReviewClassifier candidate : ServiceLoader.load(ReviewClassifier.class)) {
            if (candidate.kind() == kind) {
                candidate.configure(config);
                return candidate;
            }
        }
        String owner = kind == ModelKind.J48 ? "member C" : "member D";
        throw new AppException(ExitCode.RUNTIME_ERROR,
                "No ReviewClassifier implementation for " + kind + " yet (owner: " + owner + "). "
                        + "Register a class in META-INF/services/ari.core.ReviewClassifier.");
    }

    private static <T> T first(Class<T> type, String name, String owner) {
        Iterator<T> it = ServiceLoader.load(type).iterator();
        if (!it.hasNext()) {
            throw new AppException(ExitCode.RUNTIME_ERROR,
                    "No " + name + " implementation yet (owner: " + owner + "). "
                            + "Register a class in META-INF/services/" + type.getName() + ".");
        }
        return it.next();
    }
}
