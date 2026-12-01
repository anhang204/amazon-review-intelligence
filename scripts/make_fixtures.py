"""Sinh lại thư mục fixtures/ (dữ liệu giả, tất định theo seed).

Chạy từ thư mục gốc project:  python scripts/make_fixtures.py
Không cần thư viện ngoài. Kết quả giống hệt nhau giữa các lần chạy.
"""
import itertools
import json
import random
from pathlib import Path

SEED = 42
ROOT = Path(__file__).resolve().parent.parent
FIX = ROOT / "fixtures"

POS_PHRASES = [
    "great game", "loved the story", "runs smooth", "worth every penny", "my kids love it",
    "amazing graphics", "fun with friends", "controller feels solid", "fast shipping", "highly recommend",
]
NEG_PHRASES = [
    "stopped working", "waste of money", "boring after an hour", "laggy online", "missing the code",
    "cheap plastic", "crashes constantly", "returned it", "not as described", "disc was scratched",
]
MID_PHRASES = ["it is okay", "average at best", "some good parts", "expected more", "fine for the price"]

PLATFORMS = [
    ("PlayStation", ["Video Games", "PlayStation 4", "Games"]),
    ("PlayStation", ["Video Games", "PlayStation 5", "Accessories", "Controllers"]),
    ("Xbox", ["Video Games", "Xbox One", "Games"]),
    ("Xbox", ["Video Games", "Xbox Series X & S", "Games"]),
    ("Nintendo", ["Video Games", "Nintendo Switch", "Games"]),
    ("Nintendo", ["Video Games", "Legacy Systems", "Nintendo Systems", "Nintendo 64"]),
    ("PC", ["Video Games", "PC", "Games"]),
    ("Accessories", ["Video Games", "Accessories", "Headsets"]),
]


def make_products(rng):
    products = []
    for i in range(30):
        group, cats = PLATFORMS[i % len(PLATFORMS)]
        products.append({"parent_asin": f"B0FIX{i:05d}", "title": f"Fixture product {i}",
                         "main_category": "Video Games", "categories": cats})
    # 3 sản phẩm cuối không có metadata: phải rơi vào nhóm Other khi join.
    return products, products[:27]


def text_for(rng, rating):
    if rating >= 4:
        pool = POS_PHRASES
    elif rating == 3:
        pool = MID_PHRASES + POS_PHRASES[:2] + NEG_PHRASES[:2]
    else:
        pool = NEG_PHRASES
    parts = rng.sample(pool, k=rng.randint(2, 4))
    return ". ".join(p.capitalize() for p in parts) + "."


def make_reviews(rng, products):
    users = [f"AFIXUSER{i:04d}" for i in range(120)]
    heavy = users[:40]  # 40 user có >= 5 review, đủ cho subset SEQ
    reviews = []
    t_start, t_end = 1420070400000, 1690000000000  # 2015-01-01 .. 2023-07
    plan = [(u, rng.randint(5, 7)) for u in heavy]
    remaining = 300 - 5 - sum(n for _, n in plan)  # 5 bản ghi lỗi thêm ở cuối
    light = [u for u in users if u not in heavy]
    for k in range(remaining):
        plan.append((light[k % len(light)], 1))
    for user, n in plan:
        ts = sorted(rng.randint(t_start, t_end) for _ in range(n))
        for t in ts:
            rating = rng.choices([1, 2, 3, 4, 5], weights=[10, 7, 10, 23, 50])[0]
            prod = rng.choice(products)
            reviews.append({
                "rating": float(rating),
                "title": rng.choice(["Review", "My thoughts", "Quick take", "Honest opinion"]),
                "text": text_for(rng, rating),
                "images": [],
                "asin": prod["parent_asin"].replace("B0FIX", "B0VAR"),
                "parent_asin": prod["parent_asin"],
                "user_id": user,
                "timestamp": t,
                "helpful_vote": rng.randint(0, 12),
                "verified_purchase": rng.random() < 0.8,
            })
    rng.shuffle(reviews)

    # Bản ghi lỗi có chủ đích để Người B test bước cleaning (ghi trong fixtures/README.md).
    dup = dict(reviews[0])
    reviews.append(dup)                                            # trùng (user_id, parent_asin, timestamp)
    reviews.append(dict(reviews[1], text="   ", title=""))         # text rỗng sau trim
    reviews.append(dict(reviews[2], text="", title=" "))           # text rỗng
    bad_ts = dict(reviews[3]); bad_ts.pop("timestamp")
    reviews.append(bad_ts)                                         # thiếu timestamp
    reviews.append(dict(reviews[4], timestamp=631152000000))       # năm 1990, ngoài 1996-2023
    return reviews


def is_clean(r, seen):
    key = (r["user_id"], r["parent_asin"], r.get("timestamp"))
    ts = r.get("timestamp")
    if ts is None or not (820454400000 <= ts < 1704067200000):
        return False
    if (r["title"] + " " + r["text"]).strip() == "":
        return False
    if key in seen:
        return False
    seen.add(key)
    return True


def arff_quote(s):
    return "'" + s.replace("\\", "\\\\").replace("'", "\\'") + "'"


def write_arff(path, relation, rows):
    lines = [f"@relation {relation}", "",
             "@attribute review_text string",
             "@attribute verified_purchase {true,false}",
             "@attribute text_length numeric",
             "@attribute label {Positive,NonPositive}", "", "@data"]
    for r in rows:
        text = " ".join((r["title"] + " " + r["text"]).split())
        label = "Positive" if r["rating"] >= 4 else "NonPositive"
        lines.append(",".join([arff_quote(text), "true" if r["verified_purchase"] else "false",
                               str(len(text.split())), label]))
    path.write_text("\n".join(lines) + "\n", encoding="utf-8")


def stratified_split(rng, rows, test_ratio=0.2):
    train, test = [], []
    for positive in (True, False):
        group = [r for r in rows if (r["rating"] >= 4) == positive]
        rng.shuffle(group)
        k = round(len(group) * test_ratio)
        test += group[:k]
        train += group[k:]
    rng.shuffle(train)
    rng.shuffle(test)
    return train, test


# ------------------------------------------------------------------ toy sequences
TOY_TOKENS = {1: "PlayStation:POS", 2: "PlayStation:NEG", 3: "Nintendo:POS", 4: "PC:NEG"}
TOY_SEQUENCES = [
    [1, 2, 3, 1],
    [1, 3, 3],
    [2, 1, 3, 4],
    [1, 1, 2],
    [4, 3, 1],
    [1, 2, 4, 3],
    [3, 3, 3],
    [2, 4, 1, 3],
]
TOY_MIN_SUPPORT = 2
TOY_MAX_LENGTH = 3


def contains(seq, pattern):
    it = iter(seq)
    return all(any(x == p for x in it) for p in pattern)


def brute_force(sequences, alphabet, min_support, max_length):
    result = []
    for length in range(1, max_length + 1):
        for pattern in itertools.product(alphabet, repeat=length):
            support = sum(1 for s in sequences if contains(s, pattern))
            if support >= min_support:
                result.append((pattern, support))
    return result


def main():
    rng = random.Random(SEED)
    FIX.mkdir(exist_ok=True)

    products, meta = make_products(rng)
    reviews = make_reviews(rng, products)
    with open(FIX / "reviews_300.jsonl", "w", encoding="utf-8", newline="\n") as f:
        for r in reviews:
            f.write(json.dumps(r, ensure_ascii=False) + "\n")
    with open(FIX / "meta.jsonl", "w", encoding="utf-8", newline="\n") as f:
        for m in meta:
            f.write(json.dumps(m, ensure_ascii=False) + "\n")

    seen = set()
    clean = [r for r in reviews if is_clean(r, seen)]
    train, test = stratified_split(rng, clean)
    write_arff(FIX / "train.arff", "amazon_reviews_fixture_train", train)
    write_arff(FIX / "test.arff", "amazon_reviews_fixture_test", test)

    (FIX / "toy_sequences.txt").write_text(
        "\n".join(" ".join(map(str, s)) for s in TOY_SEQUENCES) + "\n", encoding="utf-8")
    (FIX / "token_map.csv").write_text(
        "id,token\n" + "".join(f"{k},{v}\n" for k, v in TOY_TOKENS.items()), encoding="utf-8")
    expected = brute_force(TOY_SEQUENCES, sorted(TOY_TOKENS), TOY_MIN_SUPPORT, TOY_MAX_LENGTH)
    with open(FIX / "toy_expected_patterns.csv", "w", encoding="utf-8", newline="\n") as f:
        f.write(f"# minSupport={TOY_MIN_SUPPORT} maxLength={TOY_MAX_LENGTH}; brute-force\n")
        f.write("pattern,support\n")
        for pattern, support in expected:
            f.write(" ".join(map(str, pattern)) + f",{support}\n")

    pos = sum(1 for r in clean if r["rating"] >= 4)
    print(f"reviews: {len(reviews)} raw, {len(clean)} clean ({pos} Positive)")
    print(f"train.arff: {len(train)}, test.arff: {len(test)}")
    print(f"toy patterns: {len(expected)}")


if __name__ == "__main__":
    main()
