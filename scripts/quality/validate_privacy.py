#!/usr/bin/env python3
"""Fail-closed privacy checks for staged files, tracked files and Git history."""
from __future__ import annotations

import argparse
import re
import subprocess
import sys
from pathlib import Path

FORBIDDEN_NAMES = {
    ".env", "secrets.properties", "keystore.properties", "local.properties",
    "google-services.json", "id_rsa", "id_ed25519",
}
FORBIDDEN_SUFFIXES = {
    ".jks", ".keystore", ".p12", ".pfx", ".mobileprovision",
    ".provisionprofile", ".key",
}
BACKSLASH = chr(92)
SLASH = "/"
WINDOWS_HOME = re.compile(
    r"(?i)\b[A-Z]:" + re.escape(BACKSLASH) + "Users" + re.escape(BACKSLASH)
    + r"(?!Public(?:" + re.escape(BACKSLASH) + r"|\b)|Default(?: User)?(?:"
    + re.escape(BACKSLASH) + r"|\b)|All Users(?:" + re.escape(BACKSLASH)
    + r"|\b))[A-Za-z0-9._ -]+"
)
UNIX_HOME = re.compile(
    r"(?<![A-Za-z0-9._-])" + SLASH + r"(?:Users|home)" + SLASH
    + r"(?!runner(?:" + SLASH + r"|\b)|github(?:" + SLASH + r"|\b)|root(?:"
    + SLASH + r"|\b)|build(?:" + SLASH + r"|\b)|vscode(?:" + SLASH
    + r"|\b)|sandbox(?:" + SLASH + r"|\b))[A-Za-z0-9._-]+"
    + SLASH + r"(?:Desktop|Documents|Downloads|Pictures|Videos|Music|Android|"
    + r"Projects?|workspace|work|dev|code|Library|AppData|\.config|\.cache)(?:"
    + SLASH + r"|\b)", re.IGNORECASE
)
PRIVATE_KEY = re.compile(
    rb"-----BEGIN (?:RSA |EC |OPENSSH |DSA |ENCRYPTED )?PRIVATE KEY-----"
    rb"|-----BEGIN PGP " + rb"PRIVATE KEY BLOCK-----"
)


def git_bytes(*args: str) -> bytes:
    result = subprocess.run(["git", *args], check=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    return result.stdout


def paths(staged: bool) -> list[str]:
    raw = git_bytes("diff", "--cached", "--name-only", "--diff-filter=ACMR", "-z") if staged else git_bytes("ls-files", "-z")
    return [item.decode("utf-8", "surrogateescape") for item in raw.split(b"\0") if item]


def content_for(path: str, staged: bool) -> bytes | None:
    if staged:
        try:
            return git_bytes("show", f":{path}")
        except subprocess.CalledProcessError:
            return None
    try:
        return Path(path).read_bytes()
    except OSError:
        return None


def forbidden_name(name: str) -> bool:
    path = Path(name)
    lowered = path.name.lower()
    return (
        "target" in path.parts
        or lowered in FORBIDDEN_NAMES
        or (lowered.startswith(".env.") and lowered not in {".env.example", ".env.sample"})
        or path.suffix.lower() in FORBIDDEN_SUFFIXES
    )


def inspect(name: str, data: bytes, findings: list[str]) -> None:
    if forbidden_name(name):
        findings.append(f"{name}: forbidden local/private file type is tracked or staged")
        return
    if PRIVATE_KEY.search(data[:65536]):
        findings.append(f"{name}: private-key material is tracked or staged")
        return
    if b"\0" in data[:8192]:
        return
    try:
        text = data.decode("utf-8")
    except UnicodeDecodeError:
        return
    for number, line in enumerate(text.splitlines(), 1):
        if WINDOWS_HOME.search(line) or UNIX_HOME.search(line):
            findings.append(f"{name}:{number}: possible personal workstation home path")
            break


def scan_history(findings: list[str], all_refs: bool) -> int:
    revision_args = ("rev-list", "--objects", "--all") if all_refs else ("rev-list", "--objects", "HEAD")
    raw = git_bytes(*revision_args)
    objects: dict[str, str] = {}
    checked_names: set[str] = set()
    for entry in raw.splitlines():
        parts = entry.split(b" ", 1)
        if len(parts) != 2:
            continue
        oid = parts[0].decode("ascii", "ignore")
        name = parts[1].decode("utf-8", "surrogateescape")
        if name not in checked_names:
            checked_names.add(name)
            if forbidden_name(name):
                findings.append(f"{name}: forbidden local/private file exists in reachable Git history")
        objects.setdefault(oid, name)

    process = subprocess.Popen(
        ["git", "cat-file", "--batch"],
        stdin=subprocess.PIPE,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
    )
    assert process.stdin is not None and process.stdout is not None
    seen_blobs = 0
    try:
        for oid, name in objects.items():
            process.stdin.write((oid + "\n").encode("ascii"))
            process.stdin.flush()
            header = process.stdout.readline().split()
            if len(header) != 3:
                raise RuntimeError("unexpected git cat-file response")
            size = int(header[2])
            data = process.stdout.read(size)
            process.stdout.read(1)
            if header[1] == b"blob":
                inspect(name, data, findings)
                seen_blobs += 1
    finally:
        process.stdin.close()
    stderr = process.stderr.read() if process.stderr else b""
    code = process.wait()
    if code:
        raise RuntimeError(stderr.decode("utf-8", "replace"))
    return seen_blobs


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--staged", action="store_true", help="inspect the Git index, not the working tree")
    parser.add_argument("--history", action="store_true", help="inspect history reachable from the current HEAD")
    parser.add_argument("--all-refs", action="store_true", help="inspect every fetched branch and tag")
    args = parser.parse_args()
    try:
        files = paths(args.staged)
        findings: list[str] = []
        for name in files:
            data = content_for(name, args.staged)
            if data is not None:
                inspect(name, data, findings)
        blob_count = scan_history(findings, args.all_refs) if args.history or args.all_refs else 0
    except (subprocess.CalledProcessError, FileNotFoundError, RuntimeError) as error:
        print(f"privacy check: unable to complete scan: {error}", file=sys.stderr)
        return 2

    if findings:
        print("Privacy check failed. Remove local/private data; do not paste sensitive values into logs.")
        for finding in findings:
            print(f"::error::{finding}")
        return 1
    scope = f"{len(files)} {'staged' if args.staged else 'tracked'} files"
    if args.history:
        scope += f" and {blob_count} blobs reachable from HEAD"
    if args.all_refs:
        scope += f" and {blob_count} blobs reachable from all fetched refs/tags"
    print(f"Privacy check passed for {scope}.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
