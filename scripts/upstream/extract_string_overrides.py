#!/usr/bin/env python3
"""Выносит fork-изменения строк из library-модулей в override-файлы app-модуля.

Зачем: strings.xml presentation-модулей — один из главных источников
конфликтов при sync с upstream (upstream активно правит те же строки,
что и форк). Android позволяет app-модулю переопределять строковые
ресурсы библиотек: достаточно объявить string с тем же именем в
app/src/main/res/<locale>/.

Трансформация для каждого изменённого library strings.xml:
  1. Сравнивает upstream-версию и fork-версию по имени ресурса.
  2. Все отличающиеся элементы (<string>/<plurals>/<string-array>:
     изменённые значения и добавленные форком) копируются в
     app/src/main/res/<locale>/yanime_library_strings.xml.
  3. Library-файл восстанавливается до upstream-версии — форк-диффа
     в нём больше нет, будущие sync не конфликтуют по строкам.

Запуск из корня репозитория:
  python3 scripts/upstream/extract_string_overrides.py [--dry-run]
"""

from __future__ import annotations

import re
import subprocess
import sys
from pathlib import Path

if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")

UPSTREAM = "upstream/main"
APP_RES = Path("app/src/main/res")
OVERRIDE_FILE = "yanime_library_strings.xml"
DRY_RUN = "--dry-run" in sys.argv

# Элементы верхнего уровня с атрибутом name. DOTALL — значения бывают
# многострочными; `</tag>` внутри значения встретиться не может.
ELEM_RE = re.compile(
    r"<(string|plurals|string-array)\b[^>]*\bname=\"([^\"]+)\"[^>]*>.*?</\1>"
    r"|<(string|plurals|string-array)\b[^>]*\bname=\"([^\"]+)\"[^>]*/>",
    re.DOTALL,
)


def git(*args: str) -> str:
    return subprocess.run(
        ["git", *args], check=True, capture_output=True, text=True,
        encoding="utf-8",
    ).stdout


def parse_elements(xml: str) -> dict[str, tuple[str, str]]:
    """name -> (tag, raw_element_text)."""
    out = {}
    for m in ELEM_RE.finditer(xml):
        if m.group(1):
            tag, name, raw = m.group(1), m.group(2), m.group(0)
        else:
            tag, name, raw = m.group(3), m.group(4), m.group(0)
        out[name] = (tag, raw)
    return out


def locale_dir(path: Path) -> str:
    """values-ru/... -> values-ru; values/... -> values."""
    return path.parent.name


def main() -> int:
    changed = [
        p for p in git("diff", "--name-only", f"{UPSTREAM}..HEAD").splitlines()
        if p.endswith("strings.xml")
        and "/res/values" in p
        and not p.startswith("app/")
    ]

    overrides: dict[str, list[str]] = {}
    restored = []
    for path_str in sorted(set(changed)):
        p = Path(path_str)
        up_xml = git("show", f"{UPSTREAM}:{path_str}")
        fork_xml = p.read_text(encoding="utf-8")
        up = parse_elements(up_xml)
        fork = parse_elements(fork_xml)

        differing = {
            name: raw
            for name, (tag, raw) in fork.items()
            if name not in up or up[name][1] != raw
        }
        if not differing:
            continue  # отличаются только комментарии/форматирование

        loc = locale_dir(p)
        overrides.setdefault(loc, [])
        overrides[loc].extend(differing.values())
        restored.append((path_str, len(differing)))

        if not DRY_RUN:
            git("checkout", UPSTREAM, "--", path_str)

    if DRY_RUN:
        for loc, elems in sorted(overrides.items()):
            print(f"{loc}: {len(elems)} override-элементов")
        for path_str, n in restored:
            print(f"  restore {path_str} ({n} строк)")
        return 0

    for loc, elems in sorted(overrides.items()):
        out_dir = APP_RES / loc
        out_dir.mkdir(parents=True, exist_ok=True)
        out = out_dir / OVERRIDE_FILE
        header = (
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
            "<!-- YANIME: переопределения строк library-модулей.\n"
            "     Сгенерировано scripts/upstream/extract_string_overrides.py —\n"
            "     не редактируйте вручную без причины: источник истины —\n"
            "     значения в истории форка, upstream-версии файлов восстановлены. -->\n"
            "<resources>\n"
        )
        body = "\n".join("    " + e.replace("\n", "\n    ").rstrip() for e in sorted(elems))
        out.write_text(header + body + "\n</resources>\n", encoding="utf-8")
        print(f"{out}: {len(elems)} элементов")

    for path_str, n in restored:
        print(f"restored {path_str} ({n} отличающихся строк)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
