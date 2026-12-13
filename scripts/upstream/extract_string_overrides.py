#!/usr/bin/env python3
"""Выносит fork-ИЗМЕНЁННЫЕ строки из library-модулей в override-файлы app-модуля.

Зачем: strings.xml presentation-модулей — один из главных источников
конфликтов при sync с upstream. Android позволяет app-модулю переопределять
строковые ресурсы библиотек по имени — но ТОЛЬКО для имён, которые
существуют в library-модуле: library-код компилируется против своего R-класса
и не видит ресурсы app-модуля.

Поэтому трансформация разделяет отличия на два класса:

  changed — имя есть и у upstream, но значение отличается:
            элемент копируется в app/src/main/res/<locale>/yanime_library_strings.xml,
            library-файл восстанавливается до upstream-версии.

  added   — имя есть только у форка (новая строка):
            элемент остаётся в library-файле (добавление в конец
            upstream-файла сливается без конфликтов).

Запуск из корня репозитория:
  python3 scripts/upstream/extract_string_overrides.py [--dry-run] [fork-ref]

  fork-ref — откуда брать «форк-версию» файлов (по умолчанию HEAD;
             при повторном прогоне после merge используй main).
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
_args = [a for a in sys.argv[1:] if a != "--dry-run"]
FORK_REF = _args[0] if _args else "HEAD"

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
    out = {}
    for m in ELEM_RE.finditer(xml):
        if m.group(1):
            tag, name, raw = m.group(1), m.group(2), m.group(0)
        else:
            tag, name, raw = m.group(3), m.group(4), m.group(0)
        out[name] = (tag, raw)
    return out


def locale_dir(path: Path) -> str:
    return path.parent.name


def library_strings_files() -> list[str]:
    """Все library strings.xml, отличающиеся между upstream и fork-ref."""
    out = []
    for p in git("diff", "--name-only", f"{UPSTREAM}..{FORK_REF}").splitlines():
        if (
            p.endswith("strings.xml")
            and "/res/values" in p
            and not p.startswith("app/")
        ):
            out.append(p)
    return sorted(set(out))


def main() -> int:
    overrides: dict[str, list[str]] = {}
    appended: list[tuple[str, int]] = []
    restored: list[tuple[str, int]] = []

    for path_str in library_strings_files():
        p = Path(path_str)
        if subprocess.run(
            ["git", "cat-file", "-e", f"{UPSTREAM}:{path_str}"]
        ).returncode != 0:
            continue  # файл новый у форка — upstream-версии нет, трогать не нужно
        up_xml = git("show", f"{UPSTREAM}:{path_str}")
        fork_xml = git("show", f"{FORK_REF}:{path_str}")
        up = parse_elements(up_xml)
        fork = parse_elements(fork_xml)

        changed = {
            name: raw
            for name, (tag, raw) in fork.items()
            if name in up and up[name][1] != raw
        }
        added = {
            name: raw
            for name, (tag, raw) in fork.items()
            if name not in up
        }
        if not changed and not added:
            continue  # отличаются только комментарии/форматирование

        loc = locale_dir(p)
        overrides.setdefault(loc, []).extend(changed.values())

        if not DRY_RUN:
            # upstream-версия + fork-added элементы в конец перед </resources>
            base = up_xml
            if "</resources>" in base:
                insertion = "".join(
                    "\n    " + e.replace("\n", "\n    ").rstrip()
                    for e in sorted(added.values())
                )
                if insertion:
                    base = base.replace("</resources>", insertion + "\n</resources>")
            p.write_text(base, encoding="utf-8")
        appended.append((path_str, len(added)))
        restored.append((path_str, len(changed)))

    if DRY_RUN:
        for loc, elems in sorted(overrides.items()):
            print(f"{loc}: {len(elems)} override-элементов (changed)")
        for path_str, n in restored:
            print(f"  {path_str}: changed={n}")
        for path_str, n in appended:
            print(f"  {path_str}: added-kept={n}")
        return 0

    for loc, elems in sorted(overrides.items()):
        out_dir = APP_RES / loc
        out_dir.mkdir(parents=True, exist_ok=True)
        out = out_dir / OVERRIDE_FILE
        header = (
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
            "<!-- YANIME: переопределения строк library-модулей (только изменённые\n"
            "     значения; новые строки форка остаются в самих library-файлах).\n"
            "     Сгенерировано scripts/upstream/extract_string_overrides.py. -->\n"
            "<resources>\n"
        )
        body = "\n".join("    " + e.replace("\n", "\n    ").rstrip() for e in sorted(elems))
        out.write_text(header + body + "\n</resources>\n", encoding="utf-8")
        print(f"{out}: {len(elems)} элементов")

    # Локали без changed-строк: override-файл не нужен — удаляем, если был.
    for loc_dir in APP_RES.glob("values*/" + OVERRIDE_FILE):
        loc = loc_dir.parent.name
        if loc not in overrides:
            loc_dir.unlink()
            print(f"removed empty {loc_dir}")

    for path_str, n in restored:
        print(f"{path_str}: changed={n} -> app override")
    for path_str, n in appended:
        if n:
            print(f"{path_str}: added={n} -> kept in library")
    return 0


if __name__ == "__main__":
    sys.exit(main())
