# .agent/ — Mục lục tài liệu cho agent

```
AGENTS.md (gốc repo)           trỏ vào .agent/AGENTS.md (công cụ agent tìm file này ở gốc)
CLAUDE.md                      quy ước repo gốc (vẫn đúng)
.agent/
  README.md                    file này
  AGENTS.md                    quy trình đầu/cuối phiên, định nghĩa "xong", quy ước code
  ARCHITECTURE.md              kiến trúc, luồng từng lệnh              (ổn định)
  PLAN.md                      lộ trình, mốc, ranh giới với B-E        (ổn định)
  DECISIONS.md                 quyết định kỹ thuật, chỉ nối thêm       (ổn định)
  TASKS.md                     việc, trạng thái, bằng chứng            (đổi mỗi phiên)
  PROGRESS.md                  số liệu đo được, nhật ký phiên          (đổi mỗi phiên)
  HANDOFF.md                   làm gì tiếp, lỗi tồn đọng; viết lại mỗi phiên (đổi mỗi phiên)
docs/
  CONTRACTS.md                 định dạng file trao đổi giữa các module (ARFF, CSV, output)
  REQUIREMENTS.md              giả định và ma trận yêu cầu R1-R16
.claude/                       harness: rules/, hooks/, agents/, settings.json
scripts/                       verify.sh, test_guard.py, make_fixtures.py
```

Quy tắc: các file "ổn định" đổi khi kiến trúc hoặc quyết định đổi (qua `DECISIONS.md`, cần người dùng đồng ý); các file "đổi mỗi phiên" cập nhật cuối **mỗi** phiên. Mỗi sự thật chỉ nằm một nơi: trạng thái việc ở `TASKS.md`, số liệu ở `PROGRESS.md`, lời dặn cho phiên sau ở `HANDOFF.md`.
