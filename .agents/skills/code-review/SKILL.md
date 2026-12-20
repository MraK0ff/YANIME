---
name: code-review
description: Review a YANIME pull request, branch, or diff for correctness, regressions, architecture violations, Android/Compose issues, security risks, and upstream-fork conflicts. Use before approving or merging changes.
---

# YANIME code review

## Review protocol
1. Read `AGENTS.md`, `CODING_GUIDELINES.md` and `docs/engineering/CODE_REVIEW_CHECKLIST.md`.
2. Read the task/PR description and identify the intended behavior.
3. Inspect the full diff, not only the changed lines. Read surrounding code, callers, tests and relevant module build files.
4. Trace data/control flow across affected layers. Check both mobile and TV implementations when shared behavior is involved.
5. Inspect the applicable subsystem documentation. For player work, read player architecture and provider docs; for upstream work, inspect the hotspot inventory.
6. Validate suspicious findings against actual declarations and call sites. Do not infer a bug from style preference alone.

## Findings
- Prioritize correctness, data loss, security, crashes, broken playback, compatibility and architectural boundary violations.
- Report only actionable findings with severity (Blocker/High/Medium/Low), file/line, concrete failure scenario, reason and minimal fix.
- Separate confirmed defects from risks or questions.
- Do not rewrite code or expand scope during a review unless the user explicitly asks for fixes.
- Do not report formatting issues already enforced by ktlint unless they cause a real problem.

## Verification
Check CI and test status when available. A workflow that is queued or running is not a passing workflow. Do not claim device, TV focus, Cast, PiP, live provider or CDN behavior was tested unless it was actually exercised.

## Output
List findings first, highest severity first. If no findings are found, state the inspected areas and important verification limitations.
