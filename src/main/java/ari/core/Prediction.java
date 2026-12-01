package ari.core;

/** Một dòng của predictions.csv: nhãn thật, nhãn dự đoán, xác suất lớp Positive. */
public final class Prediction {

    public final int index;
    /** Nhãn thật; null nếu file test không có nhãn. */
    public final String actual;
    public final String predicted;
    public final double probabilityPositive;

    public Prediction(int index, String actual, String predicted, double probabilityPositive) {
        this.index = index;
        this.actual = actual;
        this.predicted = predicted;
        this.probabilityPositive = probabilityPositive;
    }
}
