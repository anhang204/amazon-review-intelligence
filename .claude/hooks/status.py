#!/usr/bin/env python3
"""Hook SessionStart: in .agent/HANDOFF.md vao context va nhac quy trinh doc tai lieu,
de agent moi biet ngay dang o buoc nao truoc khi lam gi."""
import io
import os
import sys

root = os.environ.get("CLAUDE_PROJECT_DIR") or os.getcwd()
handoff = os.path.join(root, ".agent", "HANDOFF.md")

out = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8")
try:
    with io.open(handoff, encoding="utf-8") as f:
        text = f.read().strip()
except OSError:
    text = None

out.write("[Harness] Doc .agent/AGENTS.md truoc. Thu tu: .agent/HANDOFF.md -> PROGRESS.md -> TASKS.md -> "
          ".agent/ARCHITECTURE.md, DECISIONS.md, PLAN.md. Doi chieu voi code bang "
          "`bash scripts/verify.sh` truoc khi tin tai lieu.\n\n")
if text:
    out.write("--- .agent/HANDOFF.md ---\n" + text + "\n---\n")
else:
    out.write("CANH BAO: khong doc duoc .agent/HANDOFF.md.\n")
out.write("\nQuy tac: Tang 2 duoc lam, Tang 3 khong duoc lam (hook se chan/hoi). "
          "Cuoi phien: cap nhat TASKS, PROGRESS, HANDOFF (va DECISIONS neu co quyet dinh). "
          "Khong danh dau Xong khi chua xac minh.\n")
out.flush()
