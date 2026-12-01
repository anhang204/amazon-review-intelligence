package ari.testsupport;

import ari.config.AppConfig;
import ari.core.ModelKind;
import ari.core.Prediction;
import ari.core.ReviewClassifier;
import weka.classifiers.Classifier;
import weka.classifiers.rules.ZeroR;
import weka.core.Instance;
import weka.core.Instances;
import weka.core.SerializationHelper;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Cài đặt giả chỉ dùng trong test (đăng ký ở src/test/resources/META-INF/services),
 * để kiểm tra CLI chạy end-to-end trước khi Người C, D có code thật. Dùng ZeroR.
 */
public final class FakeClassifiers {

    private FakeClassifiers() {
    }

    public abstract static class Base implements ReviewClassifier {
        private Classifier model = new ZeroR();

        @Override
        public void configure(AppConfig config) {
        }

        @Override
        public void train(Instances train) throws Exception {
            model = new ZeroR();
            model.buildClassifier(train);
        }

        @Override
        public List<Prediction> predict(Instances data) throws Exception {
            List<Prediction> out = new ArrayList<>();
            int pos = data.classAttribute().indexOfValue("Positive");
            for (int i = 0; i < data.numInstances(); i++) {
                Instance row = data.instance(i);
                double[] dist = model.distributionForInstance(row);
                int best = dist[0] >= dist[1] ? 0 : 1;
                String actual = row.classIsMissing() ? null : row.stringValue(row.classIndex());
                out.add(new Prediction(i, actual, data.classAttribute().value(best), dist[pos]));
            }
            return out;
        }

        @Override
        public void save(Path file) throws Exception {
            SerializationHelper.write(file.toString(), model);
        }

        @Override
        public void load(Path file) throws Exception {
            model = (Classifier) SerializationHelper.read(file.toString());
        }
    }

    public static final class FakeJ48 extends Base {
        @Override
        public ModelKind kind() {
            return ModelKind.J48;
        }
    }

    public static final class FakeRandomForest extends Base {
        @Override
        public ModelKind kind() {
            return ModelKind.RANDOM_FOREST;
        }
    }
}
