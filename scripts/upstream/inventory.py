#!/usr/bin/env python3
"""Генерирует инвентарь отличий форка YANIME от upstream YummyTV.

Сравнивает merge-base(upstream/main, main) с main и классифицирует каждый
изменённый файл по схеме из плана модернизации форка:

  B — modified upstream file
  C — newly created custom file
  D — deleted upstream file
  E — renamed/relocated upstream file

Результат: docs/upstream/changes-inventory.json и .md.
Запуск из корня репозитория: python3 scripts/upstream/inventory.py
"""

from __future__ import annotations

import json
import subprocess
import sys

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
from collections import Counter
from datetime import datetime, timezone
from pathlib import Path

UPSTREAM = "upstream/main"
FORK = "main"
# Окно "недавней активности" upstream для оценки риска конфликтов.
UPSTREAM_ACTIVITY_SINCE = "6 months ago"
OUT_DIR = Path("docs/upstream")


def git(*args: str) -> str:
    return subprocess.run(
        ["git", *args], check=True, capture_output=True, text=True
    ).stdout


def merge_base() -> str:
    return git("merge-base", UPSTREAM, FORK).strip()


def changed_files(base: str) -> list[dict]:
    raw = git("diff", "--name-status", "-M", f"{base}..{FORK}")
    entries = []
    for line in raw.splitlines():
        parts = line.split("\t")
        status = parts[0]
        if status.startswith("R"):
            path, old = parts[2], parts[1]
            klass = "E"
        elif status == "A":
            path, klass = parts[1], "C"
        elif status == "D":
            path, klass = parts[1], "D"
        elif status == "M":
            path, klass = parts[1], "B"
        elif status == "T":
            path, klass = parts[1], "B"
        else:
            path, klass = parts[-1], "J"  # J — требует ручной проверки
        entries.append({"path": path, "git_status": status, "class": klass})
    return entries


def churn_counts(base: str) -> Counter:
    raw = git("log", "--name-only", "--pretty=format:", f"{base}..{FORK}")
    counts: Counter = Counter()
    for line in raw.splitlines():
        line = line.strip()
        if line:
            counts[line] += 1
    return counts


def upstream_activity_counts(since: str) -> Counter:
    """Сколько коммитов upstream трогали каждый файл за период."""
    raw = git("log", UPSTREAM, f"--since={since}", "--name-only", "--pretty=format:")
    counts: Counter = Counter()
    for line in raw.splitlines():
        line = line.strip()
        if line:
            counts[line] += 1
    return counts


def numstat(base: str) -> dict[str, tuple[int, int]]:
    raw = git("diff", "--numstat", "-M", f"{base}..{FORK}")
    stats = {}
    for line in raw.splitlines():
        parts = line.split("\t")
        if len(parts) == 3:
            added, removed, path = parts
            stats[path] = (
                int(added) if added.isdigit() else 0,
                int(removed) if removed.isdigit() else 0,
            )
    return stats


def area(path: str) -> str:
    top = path.split("/", 1)[0]
    if top == "source" and "/" in path:
        return f"source/{path.split('/')[1]}"
    if top == "feature" and "/" in path:
        return f"feature/{path.split('/')[1]}"
    if top == "core" and "/" in path:
        return f"core/{path.split('/')[1]}"
    return top


def main() -> int:
    try:
        base = merge_base()
    except subprocess.CalledProcessError:
        print("Не найден merge-base upstream/main и main.", file=sys.stderr)
        return 1

    entries = changed_files(base)
    churn = churn_counts(base)
    stats = numstat(base)
    up_activity = upstream_activity_counts(UPSTREAM_ACTIVITY_SINCE)

    for e in entries:
        e["area"] = area(e["path"])
        e["churn_commits"] = churn.get(e["path"], 0)
        added, removed = stats.get(e["path"], (0, 0))
        e["lines_added"], e["lines_removed"] = added, removed
        e["upstream_commits_6m"] = up_activity.get(e["path"], 0)
        # Риск конфликта: upstream активно правит файл, а форк изменил
        # существующие строки upstream (removed > 0). Чистые добавления
        # (removed == 0) git сливает автоматически и почти не конфликтуют.
        e["conflict_risk"] = (
            e["upstream_commits_6m"] * max(e["lines_removed"], 1)
            if e["class"] == "B"
            else 0
        )

    class_counts = Counter(e["class"] for e in entries)
    inventory = {
        "generated_at": datetime.now(timezone.utc).isoformat(timespec="seconds"),
        "upstream": UPSTREAM,
        "fork": FORK,
        "merge_base": base,
        "upstream_head": git("rev-parse", UPSTREAM).strip(),
        "fork_head": git("rev-parse", FORK).strip(),
        "legend": {
            "A": "unmodified upstream (не входит в diff)",
            "B": "modified upstream file",
            "C": "newly created custom file",
            "D": "deleted upstream file",
            "E": "renamed/relocated file",
            "J": "uncertain — требует ручной проверки",
        },
        "summary": {
            "total_changed": len(entries),
            "by_class": dict(sorted(class_counts.items())),
            "by_area": dict(
                sorted(Counter(e["area"] for e in entries).items())
            ),
        },
        "files": entries,
    }

    OUT_DIR.mkdir(parents=True, exist_ok=True)
    json_path = OUT_DIR / "changes-inventory.json"
    json_path.write_text(
        json.dumps(inventory, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )

    hot = sorted(entries, key=lambda e: e["churn_commits"], reverse=True)[:20]
    risky = sorted(
        (e for e in entries if e["conflict_risk"] > 0),
        key=lambda e: e["conflict_risk"],
        reverse=True,
    )[:30]
    lines = [
        "# Инвентарь отличий YANIME от upstream YummyTV",
        "",
        f"Сгенерировано: {inventory['generated_at']}",
        f"Merge-base: `{base[:9]}` · upstream HEAD: `{inventory['upstream_head'][:9]}` · fork HEAD: `{inventory['fork_head'][:9]}`",
        "",
        "Регенерация: `python3 scripts/upstream/inventory.py` (см. `docs/upstream-sync.md`).",
        "",
        "## Сводка",
        "",
        f"- Всего изменённых файлов: **{len(entries)}**",
        "",
        "| Класс | Описание | Кол-во |",
        "|---|---|---:|",
    ]
    desc = {
        "B": "modified upstream file",
        "C": "newly created custom file",
        "D": "deleted upstream file",
        "E": "renamed/relocated file",
        "J": "uncertain — ручная проверка",
    }
    for klass in sorted(class_counts):
        lines.append(f"| {klass} | {desc.get(klass, '')} | {class_counts[klass]} |")

    lines += [
        "",
        "## Топ-30 файлов по риску конфликта",
        "",
        "Риск = (коммиты upstream за 6 мес.) × (строки upstream, удалённые/изменённые форком).",
        "Файлы, где форк только добавляет строки, сливаются автоматически и в топ не попадают.",
        "",
        "| Файл | Upstream/6мес | Удалено форком | Риск |",
        "|---|---:|---:|---:|",
    ]
    for e in risky:
        lines.append(
            f"| `{e['path']}` | {e['upstream_commits_6m']} | {e['lines_removed']} | "
            f"{e['conflict_risk']} |"
        )

    lines += [
        "",
        "## Топ-20 файлов по churn (число коммитов форка, затрагивающих файл)",
        "",
        "| Файл | Класс | Коммитов | +/− |",
        "|---|---|---:|---:|",
    ]
    for e in hot:
        lines.append(
            f"| `{e['path']}` | {e['class']} | {e['churn_commits']} | "
            f"+{e['lines_added']}/−{e['lines_removed']} |"
        )

    lines += [
        "",
        "## Добавленные файлы (класс C)",
        "",
    ]
    for e in entries:
        if e["class"] == "C":
            lines.append(f"- `{e['path']}`")

    lines += ["", "## Удалённые файлы upstream (класс D)", ""]
    for e in entries:
        if e["class"] == "D":
            lines.append(f"- `{e['path']}`")

    md_path = OUT_DIR / "changes-inventory.md"
    md_path.write_text("\n".join(lines) + "\n", encoding="utf-8")

    print(f"Записано: {json_path}")
    print(f"Записано: {md_path}")
    print(f"Файлов в инвентаре: {len(entries)}; по классам: {dict(class_counts)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
