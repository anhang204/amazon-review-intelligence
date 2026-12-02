# Nguồn dữ liệu — Task B (Người B)

Dataset: **Amazon Reviews 2023** (McAuley Lab, UCSD), danh mục **Video_Games**.
Trang chủ: https://amazon-reviews-2023.github.io/

File raw **không** đưa vào repo (`data/raw/` nằm trong `.gitignore`) và không đưa vào ZIP nộp bài.

## File đã tải

| File | URL | Kích thước (byte) | Số dòng (record) |
| --- | --- | --- | --- |
| `data/raw/Video_Games.jsonl.gz` | https://mcauleylab.ucsd.edu/public_datasets/data/amazon_2023/raw/review_categories/Video_Games.jsonl.gz | 814,206,092 | 4,624,615 |
| `data/raw/meta_Video_Games.jsonl.gz` | https://mcauleylab.ucsd.edu/public_datasets/data/amazon_2023/raw/meta_categories/meta_Video_Games.jsonl.gz | 103,096,082 | 137,269 |

- Ngày tải: 2026-12-02. Toàn vẹn: `gzip -t` qua cả hai file.
- Lệnh tải (tải tiếp được khi bị ngắt):
  `curl -L --http1.1 -C - --retry 5 -o data/raw/<file> <URL>`
- Định dạng: JSON Lines nén gzip, mỗi dòng một object. Pipeline đọc trực tiếp file `.gz` (streaming), không giải nén ra đĩa.

## Schema review (đo trên 10,000 dòng đầu)

| Trường | Kiểu JSON | Có mặt | Ví dụ | Dùng trong Task B |
| --- | --- | --- | --- | --- |
| `rating` | number (float) | 10000/10000 | `4.0` | Chỉ để tạo `label`; trường `rating` của SEQ |
| `title` | string | 10000/10000 | `"It's pretty sexual. Not my fav"` | Không dùng |
| `text` | string | 10000/10000 | `"I'm playing on ps5 and ..."` | → `review_text`, `text_length` |
| `images` | array | 10000/10000 | `[]` | Không dùng |
| `asin` | string | 10000/10000 | `"B07DJWBYKP"` | Không dùng (biến thể sản phẩm) |
| `parent_asin` | string | 10000/10000 | `"B07DK1H3H5"` | Khóa join với metadata; SEQ |
| `user_id` | string | 10000/10000 | `"AGCI7FAH4GL5FI65HYLKWTMFZ2CQ"` | Gom chuỗi SEQ; **không** làm feature |
| `timestamp` | number (int) | 10000/10000 | `1608186804795` | Lọc 1996–2023; thứ tự SEQ |
| `helpful_vote` | number (int) | 10000/10000 | `0` | **Không** làm feature |
| `verified_purchase` | boolean | 10000/10000 | `true` | → `verified_purchase` {true,false} |

Missing value và kiểu lệch trên **toàn bộ** file đo bằng `profile` (`data_profile.json`, 2026-12-02, 21 giây, chạy được với `-Xmx256m`):

- 4,624,615 dòng, 0 dòng JSON hỏng, 0 trường thiếu hoặc sai kiểu ở cả 10 trường.
- Rating: 1★ 589,519 · 2★ 249,878 · 3★ 340,086 · 4★ 617,251 · 5★ 2,827,881 → Positive 3,445,132 (74.5%), NonPositive 1,179,483.
- Token title + text: min 1, trung vị 29, p90 134, p99 543, max 5,995, trung bình 60.79; không có review rỗng.
- Timestamp: 1998-11-17 → 2023-09-12, không có giá trị ngoài 1996–2023.
- 2,766,656 user; 117,742 user có ≥ 5 review (tổng 1,030,529 review), nhiều nhất 664 review/user.
- 53,653 bản ghi trùng khóa `user_id + parent_asin + timestamp`.

### Timestamp

Số nguyên **13 chữ số = Unix epoch millisecond (UTC)**. Ví dụ `1608186804795` → 2020-12-17 06:33:24.795 UTC.
Có giá trị tròn giây (`1490877431000`), là dữ liệu cũ chỉ lưu đến giây rồi nhân 1000.
Ngưỡng lọc 1996–2023 vì vậy so sánh theo millisecond:
`[1996-01-01T00:00:00Z, 2024-01-01T00:00:00Z)` = `[820454400000, 1704067200000)`.

## Schema metadata (đo trên toàn bộ 137,269 dòng)

| Trường | Kiểu | Ghi chú |
| --- | --- | --- |
| `parent_asin` | string | Có ở mọi dòng; khóa join |
| `categories` | array of string | Có ở mọi dòng nhưng **12,637 dòng (9.2%) là mảng rỗng** |
| `main_category` | string / null | 11,035 null; 81,255 là "Video Games", phần còn lại là danh mục khác (Computers, All Electronics, ...) |
| `title`, `average_rating`, `rating_number`, `features`, `description`, `images`, `videos`, `details`, `bought_together` | — | Không dùng trong Task B |
| `price` | float / null / **string** (36 dòng) | Không dùng; ghi lại vì kiểu không nhất quán |
| `store`, `author`, `subtitle` | có null | Không dùng |

## Giá trị thực tế của `categories` (gửi E để chốt ánh xạ `platform_group`)

`categories` là đường dẫn cây danh mục, phần tử đầu là gốc.

- Cấp 1: `Video Games` 124,619; rỗng 12,637; `Purchase Circles` 13.
- Cấp 2 (số sản phẩm): Legacy Systems 50,925 · PC 37,500 · Nintendo Switch 12,352 · PlayStation 4 10,145 · Xbox One 6,916 · PlayStation 5 2,001 · Mac 1,356 · PlayStation Digital Content 908 · Xbox Series X & S 646 · Game Genre of the Month 426 · Virtual Reality 349 · Online Game Services 210 · Value Games Under $20/$30/$10 376 · Video Games Accessories 110 · ~40 nhánh khuyến mãi/nhà phát hành nhỏ (< 100 mỗi nhánh).
- Cấp 3 dưới `Legacy Systems`: Nintendo Systems 23,525 · PlayStation Systems 14,987 · Xbox Systems 8,282 · Sega Systems 2,153 · Microconsoles 554 · Atari 389 · Commodore 101 · Handheld 95 · 3DO 45 · Intellivision 43 · ColecoVision 34 · Linux Games 11.
- Cấp sâu hơn có nhánh `Accessories` dưới hầu hết platform (ví dụ `Video Games > Nintendo Switch > Accessories > Controllers`).

Đề xuất ánh xạ và các câu hỏi mở: xem mục "Đề xuất platform_group" bên dưới. **Chưa áp dụng cho đến khi E đồng ý.**

## Đề xuất platform_group (trạng thái: ĐỀ XUẤT, chờ E)

Quy tắc dựa trên `categories[1]` (và `categories[2]` khi cần), không suy từ tên sản phẩm:

| Điều kiện | platform_group |
| --- | --- |
| `categories[1]` ∈ {PlayStation 4, PlayStation 5, PlayStation Digital Content} | PlayStation |
| `categories[1]` ∈ {Xbox One, Xbox Series X & S, Xbox Digital Content} | Xbox |
| `categories[1]` = Nintendo Switch | Nintendo |
| `categories[1]` ∈ {PC, Mac, Virtual Reality} | PC |
| `categories[1]` = Legacy Systems | Legacy |
| `categories[1]` = Video Games Accessories | Accessories |
| Còn lại (rỗng, khuyến mãi, nhà phát hành, ...) hoặc không tìm thấy `parent_asin` trong metadata | Other |

Câu hỏi cần E quyết:
1. Sản phẩm phụ kiện của một platform (ví dụ `Nintendo Switch > Accessories`) xếp vào platform (Nintendo) hay vào `Accessories`?
2. Máy đời cũ của hãng lớn (ví dụ `Legacy Systems > PlayStation Systems > PlayStation 2`) xếp vào `Legacy` hay vào hãng (PlayStation)?
3. `Mac` và `Virtual Reality` có gộp vào `PC` không?

## Kết quả preprocess (2026-12-02, config mặc định, seed 42)

Lệnh: `java -Xmx512m -jar target/datamining.jar preprocess --raw data/raw/Video_Games.jsonl.gz --meta data/raw/meta_Video_Games.jsonl.gz` (60 giây, 2 lượt đọc raw). Chạy lại cho `train.arff` giống hệt từng byte.

- Cleaning: 4,624,615 → 4,570,962 bản ghi sạch; chỉ loại 53,653 bản ghi trùng khóa (các luật khác loại 0).
- CLS: 20,000 bản ghi lấy ngẫu nhiên → train 16,000 (Positive 11,929 / NonPositive 4,071), test 4,000 (2,982 / 1,018). Tỷ lệ Positive ≈ 74.6%, giữ phân bố tự nhiên.
- SEQ: 114,872 user có ≥ 5 review sạch; chọn 5,000 user, 44,375 review. Mọi `parent_asin` đều có metadata.
- `platform_group` của SEQ (bảng đề xuất): Legacy 20,039 (45%) · PC 9,480 · PlayStation 4,668 · Nintendo 4,069 · Xbox 3,869 · Other 2,226 · Accessories 24. **Gửi E:** Legacy chiếm gần một nửa vì máy đời cũ của mọi hãng đều vào `Legacy`; nếu E chọn tách Legacy theo hãng (câu hỏi 2 ở trên) thì phân bố sẽ khác hẳn.

