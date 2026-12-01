# CLAUDE.md — Amazon Review Intelligence (bàn giao Task A)

File này để Claude Code đọc khi mở project. Phần đầu là quy ước của repo, phần sau là trạng thái Task A và việc tiếp theo.

> **Agent: đọc `.agent/AGENTS.md` trước.** Trạng thái và việc tiếp theo được duy trì ở `.agent/` (HANDOFF, TASKS, PROGRESS), kiến trúc và quyết định ở `.agent/`; mục "Trạng thái Task A" bên dưới là bản chụp lúc bàn giao, có thể đã cũ so với `.agent/`. Mục lục: `.agent/README.md`.

## Dự án

Đồ án data mining, 5 người, 4 ngày. Phân loại sentiment review Amazon (Video_Games) bằng J48 và Random Forest qua Weka, và khai phá sequential pattern bằng PrefixSpan tự cài. Stack: Java 11, Maven, Weka `weka-stable` 3.8.6 (khóa cứng), Jackson 2.17.2, JUnit 5.

Tài liệu gốc: Master Plan v1.1, "Thiết kế kỹ thuật — Amazon Review Intelligence", doc "Phân công 5 người". Quy ước chi tiết nằm ở `docs/CONTRACTS.md`; giả định nằm ở `docs/REQUIREMENTS.md`.

| Người | Phần | Package |
| --- | --- | --- |
| A | Khung, CLI, config, output, đóng gói, ghép report | `ari`, `ari.cli`, `ari.config`, `ari.io`, `ari.core` (interface) |
| B | Dữ liệu: raw → canonical, subset CLS/SEQ, ARFF, EDA | `ari.data` |
| C | J48 + pipeline text → feature (`PipelineFactory`) | `ari.classify.j48` |
| D | Random Forest + Evaluator (protocol, metric, holdout, error analysis) | `ari.classify.rf`, `ari.eval` |
| E | Sequence builder + PrefixSpan + baseline xáo trộn | `ari.sequence` |

## Quy ước khi sửa code

- Module của B–E nối vào CLI qua `ServiceLoader`: thêm tên lớp vào `src/main/resources/META-INF/services/ari.core.<Interface>`. Không sửa `Cli.java` để gắn module.
- Không đổi interface trong `ari.core`, schema ARFF, cột CSV hay tên file output mà không cập nhật `docs/CONTRACTS.md` trong cùng thay đổi.
- Thêm khóa config: thêm field vào `AppConfig` **và** `config/config.json`; test `ConfigLoaderTest.projectConfigMatchesDefaults` sẽ fail nếu hai nơi lệch nhau.
- Thông báo in ra console (exception message, help) viết tiếng Anh không dấu, vì console Windows hiển thị sai tiếng Việt. Comment và tài liệu viết tiếng Việt.
- Lỗi có chủ đích ném `ari.AppException` với `ExitCode` phù hợp (1 tham số, 2 file/schema, 3 runtime). Message phải nêu file và thuộc tính gây lỗi.
- Đường dẫn từ người dùng luôn đi qua `PathResolver` (tương đối theo thư mục đang đứng).
- Test chạy với thư mục làm việc là gốc project; fixture đọc bằng `Paths.get("fixtures/...")`.

## Trạng thái Task A (Người A)

### Đã xong (Day 1 và phần khung của Day 2)

- `pom.xml`: Java 11, Weka 3.8.6, Jackson, JUnit 5, surefire, maven-shade-plugin tạo `target/datamining.jar` (Main-Class `ari.Main`, gộp `META-INF/services`, manifest `Add-Opens: java.base/java.lang` cho Weka).
- Interface chung trong `ari.core`: `DataPipeline`, `PipelineFactory`, `ReviewClassifier`, `Evaluator`, `SequenceMiner`; kiểu dữ liệu `ModelKind`, `EvalResult`, `Prediction`, `Pattern`; `Modules` tìm cài đặt qua ServiceLoader và báo rõ module nào còn thiếu.
- `ari.config`: `AppConfig` + `ConfigLoader` (Jackson, gộp file lên mặc định, từ chối khóa lạ, `--set khóa=giá trị`, `--seed`).
- `ari.cli`: `Args` (parser không thư viện), `Cli` với đủ 7 lệnh `run`, `profile`, `preprocess`, `train`, `evaluate`, `predict`, `mine`; `Help`.
- `ari.io`: `PathResolver`, `OutputLayout`, `ArffData` (nạp + kiểm schema ARFF), `ResultFiles` (ghi `metrics.csv` nối thêm, `predictions.csv`, `patterns.csv`), `SequenceFiles`, `RunLog` (`run.log` + `config.used.json` + thông tin môi trường).
- `fixtures/` + `scripts/make_fixtures.py` (tất định, seed 42): 300 review raw có 5 bản ghi lỗi có chủ đích, metadata, `train.arff`/`test.arff` (236/59), toy sequences + đáp án brute-force.
- Docs: `README.md`, `docs/CONTRACTS.md`, `docs/REQUIREMENTS.md`, `fixtures/README.md`, `.gitignore`.
- Test (34 test): `ConfigLoaderTest`, `ArgsTest`, `PathResolverTest`, `ArffDataTest`, `CliTest`. `CliTest` chạy end-to-end trên fixture trong thư mục có dấu cách, dùng module giả trong `src/test/java/ari/testsupport` (ZeroR, evaluator đơn giản, miner brute-force) đăng ký ở `src/test/resources/META-INF/services`.

### Chưa kiểm bằng Maven — việc đầu tiên phải làm

Code được viết trong môi trường không truy cập được Maven Central. Đã kiểm như sau:

- Biên dịch bằng `javac --release 11` với Weka 3.9.7 và Jackson 2.21 (API dùng ở đây giống 3.8.6 / 2.17).
- Chạy 34 test bằng runner tạm, tất cả đều qua.
- Đóng fat jar thủ công rồi chạy `run`, `predict`, `mine` trong thư mục có dấu cách.

**Chưa chạy `mvn` thật.** Trên máy có Maven:

```
mvn clean verify
java -jar target/datamining.jar --help
```

Nếu lỗi resolve phiên bản (ví dụ `weka-stable 3.8.6` hoặc plugin), chỉnh phiên bản trong `pom.xml` nhưng giữ Weka khóa cứng một phiên bản.

### Lưu ý cho người khác khi gộp

- **D:** `ResultFiles` của A đã ghi `metrics.csv` và `predictions.csv`. D chỉ cần điền `EvalResult.metrics` bằng đúng tên cột (hằng số trong `EvalResult`, `EvalResult.perClass("f1", "Positive")`...) và `EvalResult.confusion`, `EvalResult.predictions`. Không cần viết exporter riêng như doc phân công ghi.
- **B:** khi đăng ký `DataPipeline` thật thì xóa test `CliTest.missingModuleIsRuntimeError`, vì test này giả định chưa có DataPipeline.
- **C, D, E:** khi có cài đặt thật trong `src/main`, ServiceLoader thấy cả cài đặt thật lẫn module giả trong test. `Modules.classifier` lấy cài đặt đầu tiên khớp `kind`, nên `CliTest` có thể chạy model thật (chậm hơn nhưng vẫn đúng). Nếu muốn test luôn dùng module giả thì đổi `Modules` cho phép chọn theo system property.
- **E:** `BruteForceMiner` trong test là đáp án để so khớp PrefixSpan; `fixtures/toy_expected_patterns.csv` có dòng chú thích `#` ở đầu.

### Việc tiếp theo của Task A (theo doc phân công)

Day 1 còn lại:
- [ ] `git init`, commit đầu tiên, tạo nhánh `develop`, push lên remote của nhóm (Claude không làm git trên máy này).
- [ ] Gửi `docs/CONTRACTS.md` cho cả nhóm, chốt trước trưa.

Day 2:
- [ ] Merge code của B, C, D, E vào `develop`; chạy `java -jar target/datamining.jar run --train fixtures/train.arff --test fixtures/test.arff` bằng module thật (mốc gộp 1).
- [ ] Bổ sung test robustness cho CLI nếu phát sinh lỗi khi gộp.

Day 3:
- [ ] `mvn clean package`; chạy `run`, `predict`, `mine` qua jar với đường dẫn tương đối, tuyệt đối, có dấu cách; kiểm dung lượng `RANDOMFOREST`.
- [ ] Viết `data_sources.md` (cùng B) và phần report về kiến trúc, CLI.
- [ ] Freeze kết quả: đối chiếu `metrics.csv` với `config.used.json` (mốc gộp 2).

Day 4:
- [ ] Ghép report từ 5 phần; clean-room test trên máy khác (thư mục có dấu cách, đúng Java của máy chấm).
- [ ] Đóng ZIP `MemberIDs_Names/` (report.pdf + code/ gồm jar, source, fixtures, train/test.arff, sequences.txt, manifest, README, config/config.json; không có file raw); mock demo; nộp.
