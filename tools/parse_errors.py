from pathlib import Path
from collections import Counter
import re
import sys

log = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("build/compile.log")
text = log.read_text(encoding="utf-8", errors="replace")
errs = [ln for ln in text.splitlines() if "错误:" in ln or "error:" in ln.lower()]
print("n", len(errs))
kinds = Counter()
files = Counter()
msgs = Counter()
pat = re.compile(r"moderndelight\\(.+?\.java):(\d+): 错误: (.*)")
pat2 = re.compile(r"moderndelight/(.+?\.java):(\d+): 错误: (.*)")
for ln in errs:
    m = pat.search(ln) or pat2.search(ln)
    if not m:
        kinds["unparsed"] += 1
        msgs[ln[-120:]] += 1
        continue
    files[m.group(1).replace("\\", "/")] += 1
    msg = m.group(3)
    msgs[msg[:140]] += 1
    if "不会覆盖" in msg:
        kinds["does not override"] += 1
    elif "找不到符号" in msg:
        kinds["cannot find symbol"] += 1
    elif "不兼容的类型" in msg:
        kinds["incompatible"] += 1
    elif "无法将类" in msg or "无法将接口" in msg:
        kinds["cannot apply"] += 1
    elif "不是抽象的" in msg:
        kinds["missing abstract"] += 1
    elif "已在" in msg or "已定义" in msg:
        kinds["already defined"] += 1
    else:
        kinds["other"] += 1
print("kinds:")
for k, v in kinds.most_common():
    print(f"  {v:3d} {k}")
print("msgs:")
for k, v in msgs.most_common(50):
    print(f"  {v:3d} {k}")
print("files:")
for k, v in files.most_common(25):
    print(f"  {v:3d} {k}")
