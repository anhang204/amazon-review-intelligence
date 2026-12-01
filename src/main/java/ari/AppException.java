package ari;

/**
 * Lỗi mang sẵn mã thoát. Thông báo phải nêu rõ file và thuộc tính gây lỗi
 * để người chấm sửa được mà không cần đọc stack trace.
 */
public class AppException extends RuntimeException {

    private final ExitCode exitCode;

    public AppException(ExitCode exitCode, String message) {
        super(message);
        this.exitCode = exitCode;
    }

    public AppException(ExitCode exitCode, String message, Throwable cause) {
        super(message, cause);
        this.exitCode = exitCode;
    }

    public ExitCode exitCode() {
        return exitCode;
    }

    public static AppException badArgs(String message) {
        return new AppException(ExitCode.BAD_ARGUMENTS, message);
    }

    public static AppException badInput(String message) {
        return new AppException(ExitCode.BAD_INPUT, message);
    }

    public static AppException runtime(String message, Throwable cause) {
        return new AppException(ExitCode.RUNTIME_ERROR, message, cause);
    }
}
