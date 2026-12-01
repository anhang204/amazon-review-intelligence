package ari.cli;

import ari.AppException;
import ari.ExitCode;
import ari.config.AppConfig;
import ari.config.ConfigLoader;
import ari.core.EvalResult;
import ari.core.Evaluator;
import ari.core.ModelKind;
import ari.core.Modules;
import ari.core.Pattern;
import ari.core.Prediction;
import ari.core.ReviewClassifier;
import ari.core.SequenceMiner;
import ari.io.ArffData;
import ari.io.OutputLayout;
import ari.io.PathResolver;
import ari.io.ResultFiles;
import ari.io.RunLog;
import ari.io.SequenceFiles;
import weka.core.Instances;

import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Điều phối 7 lệnh của datamining.jar. Lớp này chỉ đọc tham số, nạp/kiểm tra file và gọi
 * module của từng thành viên qua interface trong ari.core; không chứa thuật toán.
 */
public final class Cli {

    static final String DEFAULT_CONFIG = "config/config.json";
    static final String DEFAULT_OUT = "output";

    private static final Set<String> COMMON = set("config", "out", "seed");

    private final PrintStream out;
    private final PrintStream err;
    private final PathResolver paths;

    public Cli(PrintStream out, PrintStream err, PathResolver paths) {
        this.out = out;
        this.err = err;
        this.paths = paths;
    }

    /** Chạy một lệnh và trả về mã thoát; không gọi System.exit để test được. */
    public int execute(String[] argv) {
        RunLog log = null;
        try {
            Args args = Args.parse(argv);
            if (args.command == null) {
                out.print(Help.general());
                return ExitCode.OK.code;
            }
            if (!Help.COMMANDS.contains(args.command)) {
                throw AppException.badArgs("Unknown command: " + args.command + ". Run with --help to list commands.");
            }
            if (args.isHelp()) {
                out.print(Help.command(args.command));
                return ExitCode.OK.code;
            }

            AppConfig config = loadConfig(args);
            if ("mine".equals(args.command)) {
                // Phải áp trước log.start để config.used.json ghi đúng giá trị thực dùng.
                applyMineOverrides(args, config);
            }
            OutputLayout layout = new OutputLayout(paths.resolve(args.get("out", DEFAULT_OUT)));
            log = new RunLog(layout);
            log.start(argv, config, layout.logs().resolve("config.used.json"));

            switch (args.command) {
                case "run":
                    run(args, config, layout);
                    break;
                case "profile":
                    profile(args, config, layout);
                    break;
                case "preprocess":
                    preprocess(args, config, layout);
                    break;
                case "train":
                    train(args, config, layout);
                    break;
                case "evaluate":
                    evaluate(args, config, layout);
                    break;
                case "predict":
                    predict(args, config, layout);
                    break;
                case "mine":
                    mine(args, config, layout);
                    break;
                default:
                    throw AppException.badArgs("Unknown command: " + args.command + ". Run with --help to list commands.");
            }
            log.line("exit: 0");
            return ExitCode.OK.code;
        } catch (AppException e) {
            err.println("Error: " + e.getMessage());
            if (log != null) {
                log.line("exit: " + e.exitCode().code + " " + e.getMessage());
                if (e.getCause() != null) {
                    log.line(stackTrace(e.getCause()));
                }
            }
            return e.exitCode().code;
        } catch (Exception e) {
            err.println("Runtime error: " + e);
            if (log != null) {
                log.line("exit: 3");
                log.line(stackTrace(e));
            }
            return ExitCode.RUNTIME_ERROR.code;
        }
    }

    // ---------------------------------------------------------------- lệnh

    /** Lệnh cho người chấm: train J48 và RF trên --train, đánh giá trên --test, in bảng so sánh. */
    private void run(Args args, AppConfig config, OutputLayout layout) throws Exception {
        args.allowOnly(union(COMMON, set("train", "test")));
        Instances train = ArffData.load(paths.existingFile(args.require("train"), "--train"));
        Instances test = ArffData.load(paths.existingFile(args.require("test"), "--test"));
        checkSameHeader(train, test, args.require("train"), args.require("test"));

        Evaluator evaluator = Modules.evaluator(config);
        List<EvalResult> results = new ArrayList<>();
        for (ModelKind kind : ModelKind.values()) {
            out.println("Training " + kind.fileName + " ...");
            ReviewClassifier classifier = Modules.classifier(kind, config);
            long trainMs = timeTrain(classifier, train);
            Path modelFile = layout.model(kind);
            classifier.save(modelFile);

            EvalResult r = evaluator.holdout(classifier, test);
            fillCommon(r, "RUN", kind, "holdout", 0, config.seed);
            r.metrics.put(EvalResult.TRAIN_MS, (double) trainMs);
            r.metrics.put(EvalResult.MODEL_BYTES, (double) Files.size(modelFile));
            results.add(r);
        }
        ResultFiles.appendMetrics(layout.metricsCsv(), results);
        ResultFiles.writePredictions(layout.predictionsCsv(), results);

        out.println();
        out.print(comparisonTable(results));
        out.println();
        out.println("Models:      " + layout.models());
        out.println("Metrics:     " + layout.metricsCsv());
        out.println("Predictions: " + layout.predictionsCsv());
    }

    private void profile(Args args, AppConfig config, OutputLayout layout) throws Exception {
        args.allowOnly(union(COMMON, set("raw")));
        Path raw = paths.existingFile(args.require("raw"), "--raw");
        Modules.dataPipeline().profile(raw, layout.root, config);
        out.println("Profile written under " + layout.data());
    }

    private void preprocess(Args args, AppConfig config, OutputLayout layout) throws Exception {
        args.allowOnly(union(COMMON, set("raw", "meta")));
        Path raw = paths.existingFile(args.require("raw"), "--raw");
        Path meta = paths.existingFile(args.require("meta"), "--meta");
        Modules.dataPipeline().preprocess(raw, meta, layout.root, config);
        out.println("Preprocessed data written under " + layout.data());
    }

    private void train(Args args, AppConfig config, OutputLayout layout) throws Exception {
        args.allowOnly(union(COMMON, set("model", "train")));
        ModelKind kind = parseModel(args.require("model"));
        Instances train = ArffData.load(paths.existingFile(args.require("train"), "--train"));
        ReviewClassifier classifier = Modules.classifier(kind, config);
        long trainMs = timeTrain(classifier, train);
        Path modelFile = layout.model(kind);
        classifier.save(modelFile);
        out.printf(Locale.ROOT, "Saved %s (%d ms, %d bytes)%n", modelFile, trainMs, Files.size(modelFile));
    }

    private void evaluate(Args args, AppConfig config, OutputLayout layout) throws Exception {
        args.allowOnly(union(COMMON, set("model", "train", "test", "folds", "exp")));
        List<ModelKind> kinds = "all".equalsIgnoreCase(args.get("model", "all"))
                ? Arrays.asList(ModelKind.values())
                : Collections.singletonList(parseModel(args.get("model")));
        int folds = args.intOption("folds", config.evaluation.folds);
        if (folds < 2) {
            throw AppException.badArgs("--folds must be at least 2");
        }
        String exp = args.get("exp", "EVAL");
        Instances train = ArffData.load(paths.existingFile(args.require("train"), "--train"));
        Instances test = null;
        if (args.get("test") != null) {
            test = ArffData.load(paths.existingFile(args.get("test"), "--test"));
            checkSameHeader(train, test, args.get("train"), args.get("test"));
        }

        Evaluator evaluator = Modules.evaluator(config);
        List<EvalResult> results = new ArrayList<>();
        List<EvalResult> holdouts = new ArrayList<>();
        for (ModelKind kind : kinds) {
            out.println("Cross-validating " + kind.fileName + " (" + folds + " folds) ...");
            EvalResult cv = evaluator.crossValidate(Modules.classifier(kind, config), train, folds, config.seed);
            fillCommon(cv, exp, kind, "cv", folds, config.seed);
            results.add(cv);

            if (test != null) {
                ReviewClassifier classifier = Modules.classifier(kind, config);
                long trainMs = timeTrain(classifier, train);
                EvalResult h = evaluator.holdout(classifier, test);
                fillCommon(h, exp, kind, "holdout", 0, config.seed);
                h.metrics.put(EvalResult.TRAIN_MS, (double) trainMs);
                results.add(h);
                holdouts.add(h);
            }
        }
        ResultFiles.appendMetrics(layout.metricsCsv(), results);
        if (!holdouts.isEmpty()) {
            ResultFiles.writePredictions(layout.predictionsCsv(), holdouts);
        }
        out.println();
        out.print(comparisonTable(results));
        out.println("Metrics appended to " + layout.metricsCsv());
    }

    private void predict(Args args, AppConfig config, OutputLayout layout) throws Exception {
        args.allowOnly(union(COMMON, set("model", "test", "kind")));
        Path modelFile = paths.existingFile(args.require("model"), "--model");
        ModelKind kind = args.get("kind") != null
                ? parseModel(args.get("kind"))
                : ModelKind.fromFileName(modelFile.getFileName().toString());
        if (kind == null) {
            throw AppException.badArgs("Cannot infer the model type from file name " + modelFile.getFileName()
                    + "; add --kind j48 or --kind rf");
        }
        Instances test = ArffData.load(paths.existingFile(args.require("test"), "--test"));
        ReviewClassifier classifier = Modules.classifier(kind, config);
        classifier.load(modelFile);

        long t0 = System.nanoTime();
        List<Prediction> predictions = classifier.predict(test);
        long predictMs = (System.nanoTime() - t0) / 1_000_000;

        EvalResult r = new EvalResult();
        r.model = kind;
        r.predictions.addAll(predictions);
        ResultFiles.writePredictions(layout.predictionsCsv(), Collections.singletonList(r));
        out.printf(Locale.ROOT, "%d predictions in %d ms -> %s%n", predictions.size(), predictMs, layout.predictionsCsv());
    }

    private void mine(Args args, AppConfig config, OutputLayout layout) {
        args.allowOnly(union(COMMON, set("sequences", "token-map", "min-support", "max-length")));
        Path seqFile = paths.existingFile(args.require("sequences"), "--sequences");
        Map<Integer, String> tokens = null;
        Path tokenMap = args.get("token-map") != null
                ? paths.existingFile(args.get("token-map"), "--token-map")
                : seqFile.resolveSibling("token_map.csv");
        if (Files.isRegularFile(tokenMap)) {
            tokens = SequenceFiles.readTokenMap(tokenMap);
        }

        List<int[]> sequences = SequenceFiles.readSequences(seqFile);
        int minSupport = config.sequence.absoluteMinSupport(sequences.size());
        SequenceMiner miner = Modules.sequenceMiner();

        long t0 = System.nanoTime();
        List<Pattern> patterns = miner.mine(sequences, minSupport, config.sequence.maxLength);
        long ms = (System.nanoTime() - t0) / 1_000_000;

        ResultFiles.writePatterns(layout.patternsCsv(), patterns, sequences.size(), tokens);
        out.printf(Locale.ROOT, "%d users, minSupport=%d, maxLength=%d: %d patterns in %d ms -> %s%n",
                sequences.size(), minSupport, config.sequence.maxLength, patterns.size(), ms, layout.patternsCsv());
    }

    // ---------------------------------------------------------------- tiện ích

    /** --min-support và --max-length ghi đè config.sequence; gọi trước RunLog.start. */
    private static void applyMineOverrides(Args args, AppConfig config) {
        if (args.get("min-support") != null) {
            try {
                config.sequence.minSupport = Double.parseDouble(args.get("min-support"));
            } catch (NumberFormatException e) {
                throw AppException.badArgs("--min-support must be a number (ratio 0..1 or user count >= 1)");
            }
        }
        config.sequence.maxLength = args.intOption("max-length", config.sequence.maxLength);
    }

    private AppConfig loadConfig(Args args) {
        Path configFile;
        if (args.get("config") != null) {
            configFile = paths.existingFile(args.get("config"), "--config");
        } else {
            Path fallback = paths.resolve(DEFAULT_CONFIG);
            configFile = Files.isRegularFile(fallback) ? fallback : null;
        }
        Map<String, String> overrides = new java.util.LinkedHashMap<>(args.overrides());
        if (args.get("seed") != null) {
            overrides.put("seed", args.get("seed"));
        }
        return ConfigLoader.load(configFile, overrides);
    }

    private static ModelKind parseModel(String value) {
        try {
            return ModelKind.parse(value);
        } catch (IllegalArgumentException e) {
            throw AppException.badArgs("--model must be j48 or rf, got: " + value);
        }
    }

    private static long timeTrain(ReviewClassifier classifier, Instances train) throws Exception {
        long t0 = System.nanoTime();
        classifier.train(train);
        return (System.nanoTime() - t0) / 1_000_000;
    }

    private static void fillCommon(EvalResult r, String exp, ModelKind kind, String split, int folds, long seed) {
        if (r.experimentId == null) {
            r.experimentId = exp;
        }
        r.model = kind;
        r.split = split;
        r.folds = folds;
        r.seed = seed;
    }

    private static void checkSameHeader(Instances train, Instances test, String trainName, String testName) {
        String msg = train.equalHeadersMsg(test);
        if (msg != null) {
            throw AppException.badInput("Header of " + testName + " differs from " + trainName + ": " + msg);
        }
    }

    static String comparisonTable(List<EvalResult> results) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT, "%-14s %-8s %9s %9s %8s %8s %10s %10s%n",
                "Model", "Split", "Macro-F1", "Accuracy", "Kappa", "ROC-AUC", "Train ms", "Predict ms"));
        for (EvalResult r : results) {
            sb.append(String.format(Locale.ROOT, "%-14s %-8s %9s %9s %8s %8s %10s %10s%n",
                    r.model == null ? "?" : r.model.fileName,
                    r.split == null ? "" : r.split,
                    fmt(r.metric(EvalResult.MACRO_F1)),
                    fmt(r.metric(EvalResult.ACCURACY)),
                    fmt(r.metric(EvalResult.KAPPA)),
                    fmt(r.metric(EvalResult.ROC_AUC)),
                    whole(r.metric(EvalResult.TRAIN_MS)),
                    whole(r.metric(EvalResult.PREDICT_MS))));
        }
        return sb.toString();
    }

    private static String fmt(double v) {
        return Double.isNaN(v) ? "-" : String.format(Locale.ROOT, "%.4f", v);
    }

    private static String whole(double v) {
        return Double.isNaN(v) ? "-" : Long.toString((long) v);
    }

    private static Set<String> set(String... names) {
        return new HashSet<>(Arrays.asList(names));
    }

    private static Set<String> union(Set<String> a, Set<String> b) {
        Set<String> s = new HashSet<>(a);
        s.addAll(b);
        return s;
    }

    private static String stackTrace(Throwable t) {
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }
}
