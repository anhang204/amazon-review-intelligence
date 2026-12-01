# HANDOFF.md — Bàn giao cho phiên sau

Viết lại hoàn toàn cuối mỗi phiên (không nối thêm). Hook `SessionStart` in file này vào đầu phiên. Cập nhật lần cuối: 2026-12-01.

## Người C — Nhánh chung TaskC-An

`TaskC-An` đã gộp pipeline (C-01), ZeroR (C-02) và J48 (C-03). Harness qua 41 test cùng các lượt chạy fixture từ jar. Tách các feature tiếp theo của C từ nhánh này.

Khi có `train.arff` thật của B và `Evaluator` của D, tiếp tục EXP-02/03/06, kiểm tra rò rỉ cùng B và bàn giao cấu hình J48 được chọn để D chạy đánh giá cuối. Xem bằng chứng ở `PROGRESS.md` và trạng thái ở `TASKS.md`.

## Bàn giao Task A

Khung CLI, cấu hình, IO và đóng gói của A đã xác minh ở commit nền. Trên `TaskC-An`, J48 chạy được qua `train` và `predict`. Lệnh `run` còn chờ `Evaluator`, `profile` chờ module của B và `mine` chờ module của E.

## Làm gì tiếp (theo thứ tự)

1. Chờ B–E. Khi có code của ai đó trong `src/main/java/ari/...`: chạy `bash scripts/verify.sh`, đối chiếu `META-INF/services`, rồi xử lý A-13/A-14/A-20..22.
2. Day 3–4: xem `.agent/PLAN.md`.

## Việc của người dùng (agent không làm được)

- `git init`, commit đầu, nhánh `develop`, push.
- Gửi `docs/CONTRACTS.md` cho nhóm.
- Xóa `CliTest.missingModuleIsRuntimeError` khi B đăng ký `DataPipeline` (agent được phép làm ngoại lệ này khi điều kiện thỏa).

## Lỗi và rủi ro tồn đọng

| Mục | Mô tả |
| --- | --- |
| Bẫy ServiceLoader | Khi B–E có module thật, `Modules` lấy cài đặt **đầu tiên** thấy được; `CliTest` có thể chạy model thật (chậm hơn nhưng vẫn đúng). Muốn test luôn dùng module giả phải đổi `ari.core.Modules` (hỏi người dùng, đây là đụng `ari.core`) |
| Dương tính giả của hook | Lệnh Bash chỉ chứa chữ của một lệnh git ghi cũng bị chặn. Đưa chuỗi thử vào file và ghép chuỗi (xem `scripts/test_guard.py`) |
| Link gãy có sẵn | `docs/CONTRACTS.md` nhắc `docs/SEQUENCE_DESIGN.md` nhưng file không tồn tại (có vẻ là tài liệu E sẽ viết). Hỏi nhóm/E, đừng tự bịa nội dung |
| Java 11 | Jar mới chạy thử với JDK 21; chưa thử Java 11 |
| Giả định chưa có xác nhận | Sequence Mining bắt buộc; Weka là framework hợp lệ (`docs/REQUIREMENTS.md`) |

## Bẫy môi trường

- `mvn` không có trên PATH: dùng `bash scripts/verify.sh` (tự tìm wrapper trong `~/.m2/wrapper`), hoặc gọi `mvn.cmd` của wrapper với `JAVA_HOME` = JDK 21.
- Sửa file trong `.claude/`, `pom.xml`, `src/main/java/ari/core/` sẽ bật hộp hỏi xác nhận (đúng thiết kế). Sửa code B–E bị chặn hẳn.
- Console Windows: message in ra phải ASCII.

## Kiểm lại đầu phiên (đối chiếu tài liệu với code)

```
bash scripts/verify.sh
python scripts/test_guard.py
```
Kỳ vọng hiện tại: `VERIFY OK` (35 test, `run`/`mine`/`profile` mã 3 do thiếu module) và `GUARD OK`. Khác đi nghĩa là tài liệu đã cũ hoặc B–E đã gộp: ghi vào `PROGRESS.md` rồi cập nhật `TASKS.md`.
