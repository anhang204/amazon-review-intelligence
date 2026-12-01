package ari.testsupport;

import ari.config.AppConfig;
import ari.core.EvalResult;
import ari.core.Evaluator;
import ari.core.Prediction;
import ari.core.ReviewClassifier;
import weka.core.Instances;

import java.util.List;

/** Evaluator giả cho test CLI: chỉ tính accuracy và macro-F1 đơn giản từ dự đoán. */
public final class FakeEvaluator implements Evaluator {

    @Override
    public void configure(AppConfig config) {
    }

    @Override
    public EvalResult crossValidate(ReviewClassifier classifier, Instances train, int folds, long seed) throws Exception {
        classifier.train(train);
        return score(classifier.predict(train));
    }

    @Override
    public EvalResult holdout(ReviewClassifier trainedClassifier, Instances test) throws Exception {
        long t0 = System.nanoTime();
        List<Prediction> predictions = trainedClassifier.predict(test);
        EvalResult r = score(predictions);
        r.metrics.put(EvalResult.PREDICT_MS, (double) ((System.nanoTime() - t0) / 1_000_000));
        r.predictions.addAll(predictions);
        return r;
    }

    private static EvalResult score(List<Prediction> predictions) {
        String[] classes = {"Positive", "NonPositive"};
        int[][] cm = new int[2][2];
        for (Prediction p : predictions) {
            int a = "Positive".equals(p.actual) ? 0 : 1;
            int b = "Positive".equals(p.predicted) ? 0 : 1;
            cm[a][b]++;
        }
        double f1Sum = 0;
        for (int c = 0; c < 2; c++) {
            int tp = cm[c][c];
            int fp = cm[1 - c][c];
            int fn = cm[c][1 - c];
            double precision = tp + fp == 0 ? 0 : (double) tp / (tp + fp);
            double recall = tp + fn == 0 ? 0 : (double) tp / (tp + fn);
            double f1 = precision + recall == 0 ? 0 : 2 * precision * recall / (precision + recall);
            f1Sum += f1;
        }
        EvalResult r = new EvalResult();
        r.metrics.put(EvalResult.MACRO_F1, f1Sum / 2);
        r.metrics.put(EvalResult.ACCURACY, (double) (cm[0][0] + cm[1][1]) / Math.max(1, predictions.size()));
        r.confusion = cm;
        return r;
    }
}
