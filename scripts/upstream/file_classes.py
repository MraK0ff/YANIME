#!/usr/bin/env python3
"""Классификация файлов форка относительно upstream.

Генерирует docs/upstream/file-classes.md:
  REWRITE  — форк переписал файл (удалено >50% строк upstream или >100 строк при доминировании удалений)
  MIXED    — есть и добавления, и удаления
  ADDITIVE — почти только добавления (сливаются автоматически)
  NEW      — файл создан форком, upstream-версии нет

Usage: python3 scripts/upstream/file_classes.py
"""
import subprocess
import sys
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]
OUT = REPO / "docs" / "upstream" / "file-classes.md"
UPSTREAM = "upstream/main"
FORK = "HEAD"


def git(*args: str) -> str:
    return subprocess.check_output(
        ["git", *args], cwd=REPO, text=True, encoding="utf-8", errors="replace"
    )


def upstream_size(path: str, merge_base: str) -> int:
    try:
        content = git("show", f"{merge_base}:{path}")
    except subprocess.CalledProcessError:
        return 0
    return len(content.splitlines())


def main() -> int:
    merge_base = git("merge-base", UPSTREAM, FORK).strip()
    numstat = git("diff", "--numstat", f"{UPSTREAM}...{FORK}")

    classes: dict[str, list[tuple[str, int, int, int]]] = {
        "rewrite": [],
        "mixed": [],
        "additive": [],
        "new": [],
    }
    for line in numstat.splitlines():
        parts = line.split("\t")
        if len(parts) < 3:
            continue
        added = int(parts[0]) if parts[0].isdigit() else 0
        deleted = int(parts[1]) if parts[1].isdigit() else 0
        path = parts[2]
        size = upstream_size(path, merge_base)
        if size == 0:
            classes["new"].append((path, added, deleted, 0))
        elif deleted / size > 0.5 or (deleted > 100 and deleted > added * 1.5):
            classes["rewrite"].append((path, added, deleted, size))
        elif deleted > 0 and added > 0:
            classes["mixed"].append((path, added, deleted, size))
        else:
            classes["additive"].append((path, added, deleted, size))

    titles = [
        ("rewrite", "REWRITE — форк владеет файлом"),
        ("mixed", "MIXED — смешанные правки"),
        ("additive", "ADDITIVE — в основном добавления"),
        ("new", "NEW — новые файлы форка"),
    ]
    lines = [
        "# Классификация изменённых файлов YANIME vs upstream",
        "",
        f"Сгенерировано `scripts/upstream/file_classes.py` (merge-base `{merge_base[:9]}`).",
        "",
        "- **rewrite** — форк переписал файл; upstream-обновления почти гарантированно конфликтуют,",
        "  синхронизация = ручной порт изменений upstream в fork-структуру.",
        "- **mixed** — есть добавления и удаления; конфликт возможен, разбор точечный.",
        "- **additive** — в основном добавления; git сливает автоматически.",
        "- **new** — файл создан форком; upstream его не знает, конфликтов нет.",
        "",
    ]
    for name, title in titles:
        rows = sorted(classes[name], key=lambda r: -r[2])
        lines.append(f"## {title} ({len(rows)})")
        lines.append("")
        lines.append("| Файл | + | − | upstream строк |")
        lines.append("|---|---:|---:|---:|")
        for path, added, deleted, size in rows:
            lines.append(f"| `{path}` | {added} | {deleted} | {size} |")
        lines.append("")

    OUT.write_text("\n".join(lines), encoding="utf-8")
    counts = {k: len(v) for k, v in classes.items()}
    print(f"Записано: {OUT} — {counts}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
