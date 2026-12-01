package ari.core;

/** Hai model của Module A và tên file model bắt buộc (Thiết kế kỹ thuật, mục 6). */
public enum ModelKind {
    J48("DECISIONTREE"),
    RANDOM_FOREST("RANDOMFOREST");

    /** Tên file trong output/models/, không có đuôi. */
    public final String fileName;

    ModelKind(String fileName) {
        this.fileName = fileName;
    }

    /** Nhận "j48", "rf", "randomforest", "decisiontree" (không phân biệt hoa/thường). */
    public static ModelKind parse(String value) {
        switch (value.trim().toLowerCase()) {
            case "j48":
            case "decisiontree":
            case "tree":
                return J48;
            case "rf":
            case "randomforest":
            case "random_forest":
                return RANDOM_FOREST;
            default:
                throw new IllegalArgumentException(value);
        }
    }

    /** Đoán loại model từ tên file đã lưu, null nếu không đoán được. */
    public static ModelKind fromFileName(String name) {
        for (ModelKind kind : values()) {
            if (name.toUpperCase().startsWith(kind.fileName)) {
                return kind;
            }
        }
        return null;
    }
}
