#!/usr/bin/env python3
"""Enforce YANIME commit titles and pull-request change-size policy."""
from __future__ import annotations
import argparse, re, subprocess, sys
from pathlib import Path

ALLOWED_TAGS=("BUGFIX","CORE","MOBILE","TV","DOCS","CI","RELEASE","FEATURE","UI","TEST","INTERNAL")
TITLE_PATTERN=re.compile(r"^\[("+"|".join(ALLOWED_TAGS)+r")\] (.+)$")
VAGUE={"fix","fixed","update","updated","updates","changes","misc","stuff","wip","tmp","work in progress","various fixes","minor fixes","small fixes","code cleanup","cleanup"}
MAX_TITLE_LENGTH=100
MAX_COMMITS_PER_PR=5
MAX_CHANGED_FILES=40
MAX_CHANGED_LINES=1500

class PolicyError(Exception): pass

def validate_title(title:str, context:str)->list[str]:
    errors=[]
    if not title: return [f"{context}: заголовок пуст."]
    if title!=title.strip() or "\n" in title or "\r" in title:
        errors.append(f"{context}: заголовок должен быть одной строкой без крайних пробелов.")
    if len(title)>MAX_TITLE_LENGTH: errors.append(f"{context}: {len(title)} символов; максимум {MAX_TITLE_LENGTH}.")
    match=TITLE_PATTERN.fullmatch(title)
    if not match:
        errors.append(f"{context}: ожидается '[ТЕГ] Конкретное описание'. Допустимые теги: "+", ".join("["+t+"]" for t in ALLOWED_TAGS)+".")
        return errors
    description=match.group(2).strip()
    if len(description)<12: errors.append(f"{context}: описание слишком короткое; укажи конкретное изменение.")
    if description.casefold() in VAGUE: errors.append(f"{context}: слишком общее описание '{description}'.")
    if description[-1:] in {".","!","?"}: errors.append(f"{context}: не ставь знак препинания в конце заголовка.")
    if description and description[0].isalpha() and not description[0].isupper(): errors.append(f"{context}: описание должно начинаться с заглавной буквы.")
    if match.group(1) != "RELEASE" and not re.search(r"[А-Яа-яЁё]", description): errors.append(f"{context}: описание должно быть на русском языке.")
    if re.search(r"\s{2,}",description): errors.append(f"{context}: используй одиночные пробелы.")
    if re.search(r"(?i)\b(wip|temp|test commit|fix stuff|update stuff)\b",description): errors.append(f"{context}: временные и бессодержательные заголовки запрещены.")
    return errors

def git(*args:str)->str:
    result=subprocess.run(["git",*args],check=False,capture_output=True,text=True,encoding="utf-8")
    if result.returncode: raise PolicyError(result.stderr.strip() or f"git {' '.join(args)} failed")
    return result.stdout

def validate_range(base:str,head:str,pr_title:str,labels:set[str])->list[str]:
    errors=validate_title(pr_title,"PR title")
    commits=[x for x in git("rev-list","--reverse",f"{base}..{head}").splitlines() if x]
    if not commits:
        errors.append("В PR нет коммитов относительно base.")
        return errors
    if len(commits)>MAX_COMMITS_PER_PR and "upstream-sync" not in labels:
        errors.append(f"В PR {len(commits)} коммитов; максимум {MAX_COMMITS_PER_PR}. Объедини промежуточные изменения в логические коммиты.")
    merges=git("rev-list","--merges",f"{base}..{head}").splitlines()
    if merges: errors.append(f"В PR обнаружено merge-коммитов: {len(merges)}. Используй rebase и squash merge.")
    for sha in commits:
        subject=git("show","-s","--format=%s",sha).rstrip("\n")
        errors.extend(validate_title(subject,f"commit {sha[:10]}"))
    changed_files=[p for p in git("diff","--name-only",f"{base}...{head}").splitlines() if p]
    changed_lines=0
    for line in git("diff","--numstat",f"{base}...{head}").splitlines():
        fields=line.split("\t")
        if len(fields)>=2 and fields[0].isdigit() and fields[1].isdigit():
            changed_lines+=int(fields[0])+int(fields[1])
    if not ({"large-change","upstream-sync"}&labels):
        if len(changed_files)>MAX_CHANGED_FILES:
            errors.append(f"PR меняет {len(changed_files)} файлов; лимит {MAX_CHANGED_FILES}. Раздели изменения или добавь label large-change с обоснованием.")
        if changed_lines>MAX_CHANGED_LINES:
            errors.append(f"PR меняет {changed_lines} строк; лимит {MAX_CHANGED_LINES}. Раздели изменения или добавь label large-change с обоснованием.")
    return errors

def main()->int:
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--message-file",type=Path)
    parser.add_argument("--base")
    parser.add_argument("--head")
    parser.add_argument("--pr-title",default="")
    parser.add_argument("--labels",default="")
    args=parser.parse_args()
    try:
        if args.message_file:
            title=next((line.strip() for line in args.message_file.read_text(encoding="utf-8").splitlines() if line.strip() and not line.lstrip().startswith("#")),"")
            errors=validate_title(title,"commit title")
        elif args.base and args.head:
            labels={x.strip().casefold() for x in args.labels.split(",") if x.strip()}
            errors=validate_range(args.base,args.head,args.pr_title,labels)
        else:
            parser.error("Укажи --message-file или пару --base/--head.")
            return 2
    except (OSError,PolicyError) as error:
        print(f"Commit policy: {error}",file=sys.stderr); return 2
    if errors:
        print("Commit/PR policy FAILED:",file=sys.stderr)
        for error in errors: print(f"  - {error}",file=sys.stderr)
        return 1
    print("Commit/PR policy passed."); return 0

if __name__=="__main__": raise SystemExit(main())
