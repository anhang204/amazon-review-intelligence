# Fixtures

Dữ liệu giả, nhỏ, tất định (seed 42) để mọi người code và test song song mà không cần chờ dữ liệu thật. Sinh lại bằng `python scripts/make_fixtures.py` từ thư mục gốc project.

| File | Dùng cho | Nội dung |
| --- | --- | --- |
| `reviews_300.jsonl` | B | 300 review theo schema Amazon Reviews 2023 (rating, title, text, asin, parent_asin, user_id, timestamp, helpful_vote, verified_purchase). 40 user có 5–7 review, đủ để thử subset SEQ |
| `meta.jsonl` | B, E | Metadata 27 sản phẩm (parent_asin, categories). 3 sản phẩm cố ý không có metadata → phải vào nhóm Other |
| `train.arff`, `test.arff` | C, D, A | 236 / 59 dòng, đúng schema ARFF trong CONTRACTS, tách 80/20 phân tầng theo nhãn |
| `toy_sequences.txt` | E | 8 user, bảng chữ cái 4 token |
| `token_map.csv` | E | 1 PlayStation:POS, 2 PlayStation:NEG, 3 Nintendo:POS, 4 PC:NEG |
| `toy_expected_patterns.csv` | E | Đáp án brute-force với minSupport = 2, maxLength = 3 (18 pattern). Dòng đầu là chú thích `#` |

## Bản ghi lỗi có chủ đích trong reviews_300.jsonl

Năm dòng cuối file được thêm để B test bước cleaning; sau cleaning còn 295 review (216 Positive):

1. Trùng `(user_id, parent_asin, timestamp)` với một dòng khác
2. Text và title rỗng sau khi trim (hai dòng)
3. Thiếu `timestamp`
4. `timestamp` năm 1990, ngoài khoảng 1996–2023
