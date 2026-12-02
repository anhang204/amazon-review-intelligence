package ari.classify.j48;

import ari.AppException;
import ari.ExitCode;
import ari.config.AppConfig;
import ari.io.ArffData;
import ari.io.PathResolver;
import weka.classifiers.Evaluation;
import weka.classifiers.rules.ZeroR;
import weka.core.Instances;

import java.util.Locale;
import java.util.Random;

/** Mốc EXP-01: dự đoán lớp chiếm đa số trong phần train của mỗi fold. */
public final class ZeroRBaseline {

    private ZeroRBaseline() {
    }

    public static Evaluation crossValidate(Instances train, int folds, long seed) throws Exception {
        Instances labeled = new Instances(train);
        labeled.deleteWithMissingClass();
        if (folds < 2 || folds > labeled.numInstances()) {
            throw AppException.badArgs("ZeroR folds must be between 2 and the number of labeled training rows ("
                    + labeled.numInstances() + ")");
        }
        Evaluation result = new Evaluation(labeled);
        result.crossValidateModel(new ZeroR(), labeled, folds, new Random(seed));
        return result;
    }

    public static void main(String[] args) {
        try {
            if (args.length != 1) {
                throw AppException.badArgs("Usage: java -cp datamining.jar ari.classify.j48.ZeroRBaseline <train.arff>");
            }
            Instances train = ArffData.load(new PathResolver().existingFile(args[0], "train.arff"));
            AppConfig config = new AppConfig();
            int folds = config.evaluation.folds;
            Evaluation result = crossValidate(train, folds, config.seed);
            double macroF1 = 0.0;
            for (int label = 0; label < train.numClasses(); label++) {
                double f1 = result.fMeasure(label);
                if (!Double.isNaN(f1)) {
                    macroF1 += f1;
                }
            }
            macroF1 /= train.numClasses();
            System.out.printf(Locale.ROOT,
                    "EXP-01 ZeroR: %d labeled rows, %d folds, seed %d, accuracy %.2f%%, macro-F1 %.4f%n",
                    (int) result.numInstances(), folds, config.seed, result.pctCorrect(), macroF1);
        } catch (AppException e) {
            System.err.println(e.getMessage());
            System.exit(e.exitCode().code);
        } catch (Exception e) {
            System.err.println("ZeroR evaluation failed: " + e.getMessage());
            System.exit(ExitCode.RUNTIME_ERROR.code);
        }
    }
}
