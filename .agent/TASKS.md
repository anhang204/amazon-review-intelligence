# TASKS.md — Danh sách công việc của Người A

Trạng thái hợp lệ: `Xong (đã xác minh)`, `Đã viết, chưa xác minh`, `Đang làm`, `Chưa làm`, `Bị chặn`. Chỉ ghi `Xong` khi có bằng chứng ở cột cuối (xem định nghĩa ở `.agent/AGENTS.md` mục 4). Cập nhật lần cuối: 2026-12-02.

Chú thích bằng chứng: **V1** = `bash scripts/verify.sh` → `VERIFY OK` (2026-12-01, gồm `mvn clean verify` và smoke test jar trong thư mục có dấu cách); **S** = `target/surefire-reports`: 39 test, 0 lỗi, 0 bỏ qua (2026-12-02, trên `main` đã gộp PR #1 và #2; con số 35 lúc sửa A-12 là trước khi C thêm 4 test).

## Day 1 — Khung

| ID | Việc | Trạng thái | Bằng chứng / ghi chú |
| --- | --- | --- | --- |
| A-01 | `pom.xml` (Java 11, Weka 3.8.6, Jackson, JUnit 5, shade) | Xong (đã xác minh) | V1; jar `target/datamining.jar` 29.766.714 byte (~28 MiB, 2026-12-02) |
| A-02 | Interface và kiểu dữ liệu `ari.core`, `Modules` | Xong (đã xác minh) | V1, S (CliTest dùng qua module giả) |
| A-03 | `ari.config` (AppConfig, ConfigLoader, `--set`, `--seed`) | Xong (đã xác minh) | S: `ConfigLoaderTest`; V1: khóa config sai → mã 1 |
| A-04 | `ari.cli` (Args, Cli 7 lệnh, Help) | Xong (đã xác minh) với module giả | S: `ArgsTest`, `CliTest`; V1: `--help` 0, lệnh sai 1, thiếu `--test` 1, thiếu file 2. Lệnh chạy thật cần B–E (xem A-20) |
| A-05 | `ari.io` (PathResolver, OutputLayout, ArffData, ResultFiles, SequenceFiles, RunLog) | Xong (đã xác minh) | S: `PathResolverTest`, `ArffDataTest`, `CliTest` |
| A-06 | `fixtures/` + `scripts/make_fixtures.py` | Đã viết, chưa xác minh | Fixture được test dùng (S) nhưng chưa chạy lại `make_fixtures.py` để so tính tất định |
| A-07 | Tài liệu: README, CONTRACTS, REQUIREMENTS, fixtures/README | Đã viết, chưa xác minh | Chưa đối chiếu từng dòng với code ở phiên này |
| A-08 | Khởi tạo repo, nhánh `develop`, push | Đang làm | Repo đã có và đã push (log: commit `ee39bb1` rồi các merge của C). Còn lại: chọn nhánh mặc định, tạo `develop` nếu cần. Việc của người dùng; agent không làm git |
| A-09 | Gửi `docs/CONTRACTS.md` cho nhóm | Chưa làm | Việc của người dùng |
| A-10 | Harness: hook, settings, verify.sh, test_guard.py | Xong (đã xác minh) | `python scripts/test_guard.py` → `GUARD OK` (19 ca); V1 |
| A-11 | Hệ thống tài liệu bàn giao (thư mục `.agent/`) | Xong (đã xác minh) | Gom về `.agent/` (D-013); `status.py` in đúng HANDOFF; không còn tham chiếu `docs/context`/`docs/state` ngoài lịch sử D-010 |

## Lỗi và việc kỹ thuật đang mở

| ID | Việc | Trạng thái | Ghi chú |
| --- | --- | --- | --- |
| A-12 | **Lỗi (đã sửa):** `Cli.mine` ghi đè `sequence.minSupport`/`maxLength` sau khi `RunLog.start` đã ghi `config.used.json` | Xong (đã xác minh) | Sửa: `Cli.applyMineOverrides` gọi trong `execute()` trước `log.start`. Test mới `CliTest.mineWritesEffectiveOverridesToConfigUsed`. Bằng chứng: V1 + S (35 test, 0 lỗi) ngày 2026-12-01 |
| A-13 | Xóa `CliTest.missingModuleIsRuntimeError` | Bị chặn | Chờ B đăng ký `DataPipeline`. Ngoại lệ duy nhất cho phép xóa test |
| A-14 | Kiểm `CliTest` khi C, D, E có module thật cùng module giả | Bị chặn | `PipelineFactory` của C đã có (39 test qua); chờ `ReviewClassifier` (PR #3), D, E. `Modules` lấy cài đặt đầu tiên; nếu cần, cho chọn theo system property (cần hỏi vì là đổi hành vi `ari.core`) |

## Việc của Người C (theo dõi, không phải việc của A)

| ID | Việc | Trạng thái | Bằng chứng |
| --- | --- | --- | --- |
| C-01 | Pipeline text → feature, đăng ký `PipelineFactory` | Xong (đã xác minh) | PR #2 đã gộp vào `main`; `TextPipelineFactoryTest` 2 test; V1, S (39 test) 2026-12-02 |
| C-02 | ZeroR EXP-01 trên fixture | Xong (đã xác minh) | PR #1 đã gộp; `ZeroRBaselineTest` 2 test; chạy lại lệnh jar: accuracy 73,31%, macro-F1 0,4230 (2026-12-02) |
| C-03 | J48 và lưu/nạp `DECISIONTREE` | Chưa làm (trên `main`) | PR #3 đang là Draft, chưa gộp; chưa đăng ký `ReviewClassifier` |

## Day 2 — Gộp M1

| ID | Việc | Trạng thái | Ghi chú |
| --- | --- | --- | --- |
| A-20 | `run --train fixtures/train.arff --test fixtures/test.arff` bằng module thật | Bị chặn | Hiện thoát mã 3 `No Evaluator implementation yet` (V1) |
| A-21 | `mine` bằng module thật (E) | Bị chặn | Hiện mã 3 `No SequenceMiner implementation yet` (V1) |
| A-22 | `profile`/`preprocess` bằng module thật (B) | Bị chặn | Hiện mã 3 `No DataPipeline implementation yet` (V1) |
| A-24 | Xem Files changed của PR #3 (J48) trước khi gộp; chạy lại `verify.sh` sau khi gộp | Chưa làm | Chờ người dùng gửi ảnh và gộp |
| A-23 | Test robustness CLI nếu gộp phát sinh lỗi | Chưa làm | Tùy kết quả A-20..22 |

## Day 3 — Đóng gói, freeze M2

| ID | Việc | Trạng thái | Ghi chú |
| --- | --- | --- | --- |
| A-30 | `mvn clean package`; chạy `run`, `predict`, `mine` qua jar: đường dẫn tương đối, tuyệt đối, dấu cách | Chưa làm | Smoke test hiện có chỉ phủ `--help`, lỗi tham số, `run`/`mine`/`profile` ở mức báo thiếu module |
| A-31 | Kiểm dung lượng model `RANDOMFOREST` | Bị chặn | Cần RF thật (D) |
| A-32 | `data_sources.md` (cùng B) | Chưa làm | |
| A-33 | Phần report: kiến trúc, CLI | Chưa làm | Nguồn: `.agent/ARCHITECTURE.md` |
| A-34 | Freeze: đối chiếu `metrics.csv` với `config.used.json` | Bị chặn | Cần kết quả thật của B–E (A-12 đã xong) |

## Day 4 — Nộp

| ID | Việc | Trạng thái | Ghi chú |
| --- | --- | --- | --- |
| A-40 | Ghép report từ 5 phần | Chưa làm | |
| A-41 | Clean-room test trên máy khác (Java đúng máy chấm) | Chưa làm | Chưa kiểm jar với Java 11 thật; máy này chỉ có JDK 21 |
| A-42 | ZIP `MemberIDs_Names/` (không file raw) | Chưa làm | |
| A-43 | Mock demo, nộp | Chưa làm | |
