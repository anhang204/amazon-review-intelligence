# Amazon Review Intelligence

Phân loại sentiment review Amazon (Video_Games) bằng J48 và Random Forest, và khai phá sequential pattern bằng PrefixSpan tự cài. Java 11, Maven, Weka 3.8.6, Jackson.

## Build

```
mvn clean package
```

Kết quả: `target/datamining.jar` (fat jar, chạy không cần Maven). `mvn test` chạy riêng phần test.

## Chạy

Lệnh cho người chấm:

```
java -jar datamining.jar run --train <train.arff> --test <test.arff>
```

Lệnh này train cả J48 và Random Forest, đánh giá trên file test, in bảng so sánh và ghi `output/models/DECISIONTREE`, `output/models/RANDOMFOREST`. Với subset lớn, thêm heap: `java -Xmx4g -jar datamining.jar ...`.

Các lệnh khác (`java -jar datamining.jar --help` để xem chi tiết):

| Lệnh | Việc |
| --- | --- |
| `profile --raw <reviews.jsonl>` | Thống kê file raw |
| `preprocess --raw <reviews.jsonl> --meta <meta.jsonl>` | Lọc, làm sạch, xuất subset CLS/SEQ và ARFF |
| `train --model j48\|rf --train <arff>` | Train một model |
| `evaluate --train <arff> [--test <arff>] [--model j48\|rf\|all] [--folds k] [--exp EXP-02]` | k-fold CV, cộng holdout nếu có `--test` |
| `predict --model <file> --test <arff>` | Nạp model đã lưu và dự đoán |
| `mine --sequences <sequences.txt> [--min-support r] [--max-length n]` | PrefixSpan |

Tùy chọn chung: `--config <file>` (mặc định `./config/config.json` nếu có), `--out <dir>` (mặc định `./output`), `--seed <n>`, `--set khóa=giá trị`.

Đường dẫn tương đối được tính theo thư mục đang đứng khi gọi lệnh, không theo vị trí file jar.

Mã thoát: 0 thành công, 1 sai tham số, 2 thiếu file hoặc sai schema, 3 lỗi khi chạy.

## Tái tạo dữ liệu từ raw

1. Tải `Video_Games.jsonl` và `meta_Video_Games.jsonl` của Amazon Reviews 2023 (URL trong `data_sources.md`).
2. `java -jar datamining.jar preprocess --raw Video_Games.jsonl --meta meta_Video_Games.jsonl --seed 42`

Seed và điều kiện lọc của từng subset nằm trong manifest đi kèm.

## Cấu trúc

```
config/config.json        cấu hình mặc định
docs/CONTRACTS.md         format file trao đổi, interface, quy ước đăng ký module
docs/REQUIREMENTS.md      giả định và requirement matrix
fixtures/                 dữ liệu giả để code và test (xem fixtures/README.md)
scripts/make_fixtures.py  sinh lại fixtures
src/main/java/ari/        cli, config, io (Người A); core = interface chung
```
