package ari.cli;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Nội dung --help. Viết tiếng Anh không dấu để hiển thị đúng trên mọi console Windows. */
final class Help {

    static final List<String> COMMANDS = Collections.unmodifiableList(Arrays.asList(
            "run", "profile", "preprocess", "train", "evaluate", "predict", "mine"));

    private static final String COMMON =
            "Common options:\n"
                    + "  --config <file>      config JSON (default: ./config/config.json if present)\n"
                    + "  --out <dir>          output directory (default: ./output)\n"
                    + "  --seed <n>           random seed (overrides config)\n"
                    + "  --set key=value      override any config key, e.g. --set j48.minNumObj=10\n";

    private Help() {
    }

    static String general() {
        return "Amazon Review Intelligence - datamining.jar\n\n"
                + "Usage: java -jar datamining.jar <command> [options]\n\n"
                + "Commands:\n"
                + "  run         train J48 and Random Forest on --train, evaluate on --test, print comparison\n"
                + "  profile     statistics of a raw review file\n"
                + "  preprocess  filter, clean, export CLS/SEQ subsets and ARFF\n"
                + "  train       train one model (--model j48|rf)\n"
                + "  evaluate    k-fold cross-validation, plus holdout if --test is given\n"
                + "  predict     load a saved model and predict an ARFF file\n"
                + "  mine        PrefixSpan sequential pattern mining\n\n"
                + COMMON
                + "\nExit codes: 0 ok, 1 bad arguments, 2 missing file or wrong schema, 3 runtime error\n"
                + "Run 'java -jar datamining.jar <command> --help' for command options.\n";
    }

    static String command(String name) {
        String body;
        switch (name) {
            case "run":
                body = "Usage: run --train <train.arff> --test <test.arff>\n"
                        + "Trains J48 and Random Forest, evaluates both on the test file, prints a comparison\n"
                        + "table and writes <out>/models/DECISIONTREE and <out>/models/RANDOMFOREST.\n";
                break;
            case "profile":
                body = "Usage: profile --raw <reviews.jsonl>\n";
                break;
            case "preprocess":
                body = "Usage: preprocess --raw <reviews.jsonl> --meta <meta.jsonl>\n";
                break;
            case "train":
                body = "Usage: train --model j48|rf --train <train.arff>\n";
                break;
            case "evaluate":
                body = "Usage: evaluate --train <train.arff> [--test <test.arff>] [--model j48|rf|all]\n"
                        + "                [--folds <k>] [--exp <EXP-id>]\n";
                break;
            case "predict":
                body = "Usage: predict --model <model file> --test <file.arff> [--kind j48|rf]\n";
                break;
            case "mine":
                body = "Usage: mine --sequences <sequences.txt> [--token-map <token_map.csv>]\n"
                        + "            [--min-support <ratio or count>] [--max-length <n>]\n";
                break;
            default:
                return general();
        }
        return body + "\n" + COMMON;
    }
}
