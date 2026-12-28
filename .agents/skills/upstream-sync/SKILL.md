---
name: upstream-sync
description: Safely inspect, prepare, or resolve a merge of Helandy/YummyTV upstream into the MraK0ff/YANIME fork, including conflict analysis, validation, hotspot review, and sync reporting.
---

# YANIME upstream synchronization

## Mandatory reading
- `docs/upstream-sync.md`
- `docs/upstream/hotspots.md`
- `docs/upstream/changes-inventory.md`
- `CODING_GUIDELINES.md` fork and attribution sections

## Safety invariants
- `origin` is YANIME; `upstream` is Helandy/YummyTV.
- Never merge upstream directly into `main`.
- Use `upstream-sync/<date>-<sha>` integration branches and a PR.
- Do not force-push, rewrite shared history or auto-select ours/theirs for conflicts.
- Preserve YANIME-specific functionality, LICENSE, NOTICE and attribution.
- Do not push, open/merge a PR or change protected branches unless the user authorized that action.

## Workflow
1. Check repository state is clean and no merge/rebase/cherry-pick is in progress.
2. Verify remotes and current branch/base SHA.
3. Run the documented preflight/fetch/sync scripts; do not improvise a direct merge.
4. Review every conflict. For hotspot files, inspect both upstream and fork history and port compatible fixes manually.
5. Preserve workflow differences documented for YANIME; do not restore upstream workflows blindly.
6. Run `scripts/upstream/validate.sh`, relevant unit tests and the YANIME CI — только если это не требует запуска Gradle; Gradle-проверки выполняет пользователь (AGENTS.md §5).
7. Regenerate the upstream change inventory with `python3 scripts/upstream/inventory.py`.
8. Review the report and complete diff; create a PR for human review.

## Conflict principles
- Keep fork behavior unless the task explicitly removes it.
- Port security, correctness and compatibility fixes from upstream where relevant.
- Do not replace a fork-reworked file wholesale with upstream.
- Treat documentation, strings, manifests, Gradle properties and workflows according to the per-file strategy in hotspots/docs.

## Completion
Report upstream commit range, sync branch, conflicts and their resolutions, validation commands/results, inventory update and remaining manual/device verification. Leave the merge unmerged until explicitly approved.
