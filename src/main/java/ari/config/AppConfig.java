package ari.config;

/**
 * Cấu hình dùng chung cho mọi module, đọc từ config.json (xem docs/CONTRACTS.md).
 * Giá trị mặc định ở đây trùng với config/config.json để chạy được cả khi không có file.
 *
 * Quy ước: rf.maxDepth = 0 nghĩa là không giới hạn; rf.numExecutionSlots = 0 nghĩa là
 * dùng số nhân CPU; sequence.minSupport là tỷ lệ số user (0..1), đổi sang số tuyệt đối
 * bằng {@link Sequence#absoluteMinSupport(int)}.
 */
public class AppConfig {

    public long seed = 42;
    public Data data = new Data();
    public Filter filter = new Filter();
    public J48 j48 = new J48();
    public RandomForest rf = new RandomForest();
    public Evaluation evaluation = new Evaluation();
    public Sequence sequence = new Sequence();

    public static class Data {
        public int clsSize = 20000;
        public int seqUsers = 5000;
        public int seqMinReviewsPerUser = 5;
        public double testRatio = 0.2;
    }

    public static class Filter {
        public int wordsToKeep = 1500;
        public int minTermFreq = 5;
        public int attributesToKeep = 400;
        public boolean classBalancer = false;
    }

    public static class J48 {
        public double confidenceFactor = 0.25;
        public int minNumObj = 2;
    }

    public static class RandomForest {
        public int numIterations = 100;
        public int maxDepth = 0;
        public int numExecutionSlots = 0;

        /** Số luồng thực dùng: 0 trong config nghĩa là bằng số nhân CPU. */
        public int effectiveExecutionSlots() {
            return numExecutionSlots > 0 ? numExecutionSlots : Runtime.getRuntime().availableProcessors();
        }
    }

    public static class Evaluation {
        public int folds = 10;
        public int tuningFolds = 3;
    }

    public static class Sequence {
        public double minSupport = 0.10;
        public int maxLength = 3;
        public int minEvents = 3;
        public int maxEvents = 50;

        /** Đổi tỷ lệ minSupport sang số user tuyệt đối, tối thiểu là 1. */
        public int absoluteMinSupport(int userCount) {
            if (minSupport >= 1.0) {
                return (int) minSupport;
            }
            return Math.max(1, (int) Math.ceil(minSupport * userCount));
        }
    }
}
