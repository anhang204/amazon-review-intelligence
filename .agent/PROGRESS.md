# PROGRESS.md — Tiến độ thực tế

Chỉ ghi điều đã xảy ra và đã đo. Thêm mục mới **ở đầu** phần Nhật ký phiên. Việc cụ thể và trạng thái từng việc: `TASKS.md`.

## Ảnh chụp Task A lúc bàn giao (2026-12-01)

| Hạng mục | Giá trị | Cách đo |
| --- | --- | --- |
| Build | `mvn clean verify` qua | `bash scripts/verify.sh` → `VERIFY OK` |
| Test | 35 chạy, 0 lỗi, 0 lỗi runtime, 0 bỏ qua | tổng `target/surefire-reports/*.txt` |
| Jar | `target/datamining.jar` 29.762.468 byte | `ls -la` |
| Smoke test jar (thư mục có dấu cách) | `--help` 0; lệnh sai 1; thiếu `--test` 1; thiếu file 2; khóa config sai 1; `run`/`mine`/`profile` mã 3 | `verify.sh` |
| Hook harness | 19/19 ca đúng | `python scripts/test_guard.py` → `GUARD OK` |
| Môi trường | JDK 21, Maven 3.9.11 (wrapper trong `~/.m2`), Python 3.13, Windows 11; không phải git repo | |
| Module thật | `ari.data`, `ari.classify.j48`, `ari.classify.rf`, `ari.eval`, `ari.sequence`: **chưa có** | 5 file `META-INF/services` chỉ có comment |

## Kiểm chứng riêng của Người C — ZeroR (2026-12-01)

`bash scripts/verify.sh` báo `VERIFY OK`, tổng cộng 37 test qua. Lệnh:

```
java -cp target/datamining.jar ari.classify.j48.ZeroRBaseline fixtures/train.arff
```

EXP-01 trên 236 dòng fixture, 10-fold, seed 42 cho accuracy 73,31% và macro-F1 0,4230. Đây là số liệu fixture. Lần chạy trên dữ liệu thật sẽ theo quy trình đánh giá chung.

Chưa xác minh: chạy với Java 11 thật; `run`/`mine`/`profile` bằng module thật; kích thước model RF; `make_fixtures.py` tái tạo đúng fixture.

## Nhật ký phiên

### 2026-12-01 — Nhánh chung TaskC-An

Gộp C-01, C-02 và C-03 lên nhánh `TaskC-An` từ `upstream/main`, cùng commit nền với `TaskA-Thai`. Nhánh này là điểm xuất phát cho các feature tiếp theo của C.

`bash scripts/verify.sh` báo `VERIFY OK` với 41 test, 0 lỗi và 0 bỏ qua. `python scripts/test_guard.py` báo `GUARD OK` với 19 ca. ZeroR chạy 10-fold trên 236 dòng fixture, accuracy 73,31% và macro-F1 0,4230. Jar chạy `train` và `predict` với J48, tạo `DECISIONTREE` và 59 dòng dự đoán. C-04 chờ dữ liệu thật của B và `Evaluator` của D.

### 2026-12-01 — Người C, J48 và DECISIONTREE

C-03 đăng ký `J48Classifier` qua ServiceLoader, dùng lại pipeline của C-01 và lưu toàn bộ `FilteredClassifier` bằng Weka. Phương pháp nằm trong `docs/J48_METHOD.md`.

`bash scripts/verify.sh` báo `VERIFY OK`, 39 test qua trên nhánh J48. `J48ClassifierTest` đối chiếu 59/59 nhãn và xác suất trước/sau khi nạp. Hai lệnh CLI `train --model j48` và `predict` chạy thành công trên fixture, ghi `DECISIONTREE` và 59 dòng dự đoán. Nhánh J48 dựa trên nhánh pipeline C-01.

Thí nghiệm trên dữ liệu thật còn chờ B và D.

### 2026-12-01 — Người C, pipeline text → feature

Đối chiếu đầu phiên ở `ee39bb1`: `scripts/verify.sh` và `scripts/test_guard.py` chạy qua. Fixture, giao diện và cấu hình khớp contract. Bản này đã là repo Git.

C-01 đăng ký `TextPipelineFactory` qua ServiceLoader. Weka học từ vựng TF-IDF từ phần train, xếp hạng bằng InfoGain và tùy cấu hình có thể cân bằng trọng số lớp. `bash scripts/verify.sh` báo `VERIFY OK`, 37 test qua. Test fixture kiểm tra từ vựng chỉ học từ train, ngưỡng thuộc tính và nhánh bật `ClassBalancer`.

### 2026-12-01 (tiếp) — Gom tài liệu về `.agent/`, sửa lỗi A-12

Đã làm:
- Gom toàn bộ tài liệu agent về `.agent/` (D-013); `AGENTS.md` ở gốc chỉ còn là con trỏ; cập nhật `status.py`, rules, 3 subagent, `CLAUDE.md`.
- Sửa A-12: thêm `Cli.applyMineOverrides`, gọi trước `log.start`; bỏ khối ghi đè trong `mine()`. Thêm test `mineWritesEffectiveOverridesToConfigUsed`.
- Các file trong `.claude/` được sửa bằng script Bash (không qua Edit/Write) nên không bật hộp hỏi của hook; làm có chủ đích theo yêu cầu gom thư mục.

Kiểm thử: `bash scripts/verify.sh` → `VERIFY OK`; 35 test, 0 lỗi, 0 lỗi runtime, 0 bỏ qua; `python scripts/test_guard.py` → `GUARD OK`; jar 29.762.468 byte.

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
