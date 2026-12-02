# HANDOFF.md — Bàn giao cho phiên sau

Viết lại hoàn toàn cuối mỗi phiên (không nối thêm). Hook `SessionStart` in file này vào đầu phiên. Cập nhật lần cuối: 2026-12-02.

## Đang ở đâu

Người A (khung, CLI, config, output, đóng gói). Khung **xong và đã xác minh**. Repo đã lên GitHub; nhánh `main` đã gộp PR #1 (C-02 ZeroR) và PR #2 (C-01 pipeline TF-IDF) của Người C. Trên `main`: `bash scripts/verify.sh` → `VERIFY OK`, **39 test, 0 lỗi**. PR #3 (C-03 J48) **chưa gộp**, đang là Draft. Số liệu và bằng chứng: `PROGRESS.md`; từng việc: `TASKS.md`.

Module thật hiện có: chỉ `PipelineFactory` (`TextPipelineFactory`, của C). B, D, E chưa có code; `ReviewClassifier` chờ PR #3. Vì vậy `run`/`mine`/`profile` vẫn thoát mã 3.

## Làm gì tiếp (theo thứ tự)

1. **PR #3 (J48):** khi người dùng gộp, chạy `bash scripts/verify.sh`. Việc chính là A-14: `Modules.classifier` lấy cài đặt **đầu tiên** trong ServiceLoader; trong test, `target/classes` (module thật) thường đứng trước `target/test-classes` (module giả), nên `CliTest` có thể chạy J48 thật. Kiểm xem test còn đúng và còn nhanh không.
2. Chờ B, D, E. Khi có code của ai đó trong `src/main/java/ari/...`: chạy `verify.sh`, đối chiếu `META-INF/services`, rồi xử lý A-13, A-14, A-20..22.
3. Day 3–4: xem `.agent/PLAN.md`.

## Việc của người dùng (agent không làm được)

- Chọn nhánh mặc định trên GitHub (hiện `TaskA-Thai`; nhánh chung của nhóm nên là `main` hoặc `develop`: Settings → General → Default branch). Tạo `develop` nếu nhóm muốn dùng.
- Nhắc C bỏ Draft ở PR #3, rồi gộp. Gửi ảnh tab Files changed của PR #3 cho agent xem trước.
- Gửi `docs/CONTRACTS.md` cho nhóm (A-09).
- Xóa `CliTest.missingModuleIsRuntimeError` khi B đăng ký `DataPipeline` (agent được phép làm ngoại lệ này khi điều kiện thỏa).
- Nhắc C: C đang ghi vào 3 file `.agent/` của A; nên ghi việc của C vào `TASKS.md`/`PROGRESS.md` theo cùng khuôn, không chèn mục giữa các bảng.

## Việc của Người C (để người ghép biết)

- C-01 pipeline và C-02 ZeroR đã gộp vào `main` và đã xác minh. Lệnh chạy ZeroR: `java -cp target/datamining.jar ari.classify.j48.ZeroRBaseline fixtures/train.arff`.
- `ZeroRBaseline.main` dùng `new AppConfig()` (giá trị mặc định), không đọc `config/config.json`, nên `--set` và `--seed` không có tác dụng với nó. Chưa sai vì test buộc mặc định khớp file config; hỏi C xem sẽ nối vào Evaluator của D không.
- `TextPipelineFactory` ép `config.seed` từ `long` sang `int` khi `setSeed`; chỉ cần để ý nếu seed lớn.

## Lỗi và rủi ro tồn đọng

| Mục | Mô tả |
| --- | --- |
| Bẫy ServiceLoader (A-14) | Xem bước 1 ở trên. Muốn test luôn dùng module giả phải đổi `ari.core.Modules` (hỏi người dùng, đây là đụng `ari.core`) |
| Dương tính giả của hook | Lệnh Bash chỉ chứa chữ của một lệnh git ghi cũng bị chặn; `git branch -a` cũng bị chặn (chỉ `status`/`diff`/`log` được dùng). Đưa chuỗi thử vào file và ghép chuỗi (xem `scripts/test_guard.py`) |
| Link gãy có sẵn | `docs/CONTRACTS.md` nhắc `docs/SEQUENCE_DESIGN.md` nhưng file không tồn tại (có vẻ là tài liệu E sẽ viết). Hỏi nhóm/E, đừng tự bịa nội dung |
| Java 11 | Jar mới chạy thử với JDK 21; chưa thử Java 11 |
| Giả định chưa có xác nhận | Sequence Mining bắt buộc; Weka là framework hợp lệ (`docs/REQUIREMENTS.md`) |

## Bẫy môi trường

- `mvn` không có trên PATH: dùng `bash scripts/verify.sh` (tự tìm wrapper trong `~/.m2/wrapper`), hoặc gọi `mvn.cmd` của wrapper với `JAVA_HOME` = JDK 21.
- `gh` chưa cài, agent không đọc được PR trên GitHub; người dùng gửi ảnh chụp.
- Sửa file trong `.claude/`, `pom.xml`, `src/main/java/ari/core/` sẽ bật hộp hỏi xác nhận (đúng thiết kế). Sửa code B–E bị chặn hẳn.
- Console Windows: message in ra phải ASCII.

## Kiểm lại đầu phiên (đối chiếu tài liệu với code)

```
bash scripts/verify.sh
python scripts/test_guard.py
```
Kỳ vọng hiện tại (trên `main` đã gộp #1, #2): `VERIFY OK`, 39 test, `run`/`mine`/`profile` mã 3 do thiếu module, và `GUARD OK`. Khác đi nghĩa là tài liệu đã cũ hoặc có thêm PR đã gộp: ghi vào `PROGRESS.md` rồi cập nhật `TASKS.md`.
