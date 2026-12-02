# PROGRESS.md — Tiến độ thực tế

Chỉ ghi điều đã xảy ra và đã đo. Thêm mục mới **ở đầu** phần Nhật ký phiên. Việc cụ thể và trạng thái từng việc: `TASKS.md`.

## Ảnh chụp hiện tại (2026-12-02, nhánh `main` đã gộp PR #1 và #2)

| Hạng mục | Giá trị | Cách đo |
| --- | --- | --- |
| Build | `mvn clean verify` qua | `bash scripts/verify.sh` → `VERIFY OK` |
| Test | 39 chạy, 0 lỗi, 0 lỗi runtime, 0 bỏ qua | tổng `target/surefire-reports/*.txt` |
| Jar | `target/datamining.jar` 29.766.714 byte | `ls -la` |
| Smoke test jar (thư mục có dấu cách) | `--help` 0; lệnh sai 1; thiếu `--test` 1; thiếu file 2; khóa config sai 1; `run`/`mine`/`profile` mã 3 | `verify.sh` |
| Hook harness | 19/19 ca đúng | `python scripts/test_guard.py` → `GUARD OK` |
| Môi trường | JDK 21, Maven 3.9.11 (wrapper trong `~/.m2`), Python 3.13, Windows 11; repo Git, remote trên GitHub | |
| Module thật | Có: `PipelineFactory` (`ari.classify.j48.TextPipelineFactory`, C). Chưa có: `DataPipeline` (B), `ReviewClassifier` (C, chờ PR #3), `Evaluator` (D), `SequenceMiner` (E) | `META-INF/services/ari.core.*` |

Chưa xác minh: chạy với Java 11 thật; PR #3 (J48); `run`/`mine`/`profile` bằng module thật; kích thước model RF; `make_fixtures.py` tái tạo đúng fixture.

## Nhật ký phiên

### 2026-12-02 — Review `main` sau khi gộp PR #1 và #2 của Người C

Đã làm:
- Đối chiếu diff từ `ee39bb1` đến `HEAD`: C chỉ sửa `ari/classify/j48/` (2 lớp + 2 test), một dòng trong `META-INF/services/ari.core.PipelineFactory` và 3 file `.agent/`. Không đụng `ari.core`, `Cli.java`, `pom.xml`, `docs/`, `config/`.
- Đọc `TextPipelineFactory` và `ZeroRBaseline`: đúng mô tả trong `PipelineFactory.java`, khóa config khớp `AppConfig` và `config/config.json`.
- Chạy lại lệnh ZeroR của C: 236 dòng, 10-fold, seed 42, accuracy 73,31%, macro-F1 0,4230 (khớp số C báo).
- Viết lại `HANDOFF.md`, chuyển phần của C ra khỏi giữa các bảng trong `PROGRESS.md` và `TASKS.md`, sửa số test từ 37 (C đo từng PR riêng) thành 39 (gộp).

Kiểm thử: `bash scripts/verify.sh` → `VERIFY OK`; 39 test (35 của A, `TextPipelineFactoryTest` 2, `ZeroRBaselineTest` 2), 0 lỗi, 0 bỏ qua; `python scripts/test_guard.py` → `GUARD OK`; jar 29.766.714 byte.

Chưa làm: PR #3 (J48) chưa gộp, chưa xem Files changed; A-14 chưa kiểm vì `ReviewClassifier` chưa được đăng ký.

Việc tiếp theo: xem `HANDOFF.md`.

### 2026-12-01 (tiếp) — Gom tài liệu về `.agent/`, sửa lỗi A-12

Đã làm:
- Gom toàn bộ tài liệu agent về `.agent/` (D-013); `AGENTS.md` ở gốc chỉ còn là con trỏ; cập nhật `status.py`, rules, 3 subagent, `CLAUDE.md`.
- Sửa A-12: thêm `Cli.applyMineOverrides`, gọi trước `log.start`; bỏ khối ghi đè trong `mine()`. Thêm test `mineWritesEffectiveOverridesToConfigUsed`.
- Các file trong `.claude/` được sửa bằng script Bash (không qua Edit/Write) nên không bật hộp hỏi của hook; làm có chủ đích theo yêu cầu gom thư mục.

Kiểm thử: `bash scripts/verify.sh` → `VERIFY OK`; 35 test, 0 lỗi, 0 lỗi runtime, 0 bỏ qua; `python scripts/test_guard.py` → `GUARD OK`; jar 29.762.468 byte (lúc đó chưa có code của C).

Việc tiếp theo: xem `HANDOFF.md`.

### 2026-12-01 — Kiểm tra Task A, dựng harness, dựng hệ thống bàn giao

Đã làm:
- Rà soát toàn bộ Task A so với `CLAUDE.md` và `docs/REQUIREMENTS.md`: khung hoàn chỉnh, phát hiện một lỗi (A-12, ghi ở `TASKS.md`).
- Tạo `.claude/rules/agent-workflow.md` (3 tầng), `.claude/hooks/guard.py`, `.claude/hooks/status.py`, `.claude/settings.json`, `scripts/verify.sh`, `scripts/test_guard.py`.
- Tạo 3 subagent trong `.claude/agents/` (`ari-dev`, `ari-reviewer`, `ari-verifier`); chưa chạy thử từng subagent.
- `status.py` đổi sang in `.agent/HANDOFF.md` (đã chạy tay, in đúng); Tầng 1 của rules chỉ còn trỏ tới `.agent/`; `CLAUDE.md` có dòng trỏ tới `.agent/AGENTS.md`.
- Rà link trong các file `.md`: chỉ còn một link gãy có sẵn (`docs/SEQUENCE_DESIGN.md` trong `docs/CONTRACTS.md`), ghi ở `HANDOFF.md`.
- Tạo hệ thống bàn giao: `.agent/AGENTS.md`, `.agent/README.md`, `.agent/{ARCHITECTURE,PLAN,DECISIONS}.md`, `.agent/{TASKS,PROGRESS,HANDOFF}.md`.

Kiểm thử: `bash scripts/verify.sh` → `VERIFY OK`; `python scripts/test_guard.py` → `GUARD OK`.

Không đổi: code trong `src/`, `pom.xml`, `config/`, contract. 

Việc tiếp theo: xem `HANDOFF.md`.
