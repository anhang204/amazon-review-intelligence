package ari;

/** Mã thoát của chương trình (Thiết kế kỹ thuật, mục 6). */
public enum ExitCode {
    OK(0),
    /** Sai tham số dòng lệnh hoặc giá trị cấu hình. */
    BAD_ARGUMENTS(1),
    /** Thiếu file hoặc file sai schema. */
    BAD_INPUT(2),
    /** Lỗi khi chạy, kể cả module chưa được cài. */
    RUNTIME_ERROR(3);

    public final int code;

    ExitCode(int code) {
        this.code = code;
    }
}
