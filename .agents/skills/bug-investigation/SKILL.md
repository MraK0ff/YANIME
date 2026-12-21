---
name: bug-investigation
description: Reproduce and diagnose a YANIME crash, incorrect UI state, playback failure, data inconsistency, or regression; identify the root cause and implement a minimal verified fix.
---

# Bug investigation

## 1. Reproduce and scope
1. Read root instructions and relevant subsystem docs.
2. Capture exact observed behavior, expected behavior, device/platform, app version and reproduction steps when available.
3. Inspect logs, stack traces, crash reports, recent diffs and the complete call chain.
4. Separate confirmed facts from hypotheses. Do not start with a speculative code change.

## 2. Find root cause
1. Trace data from UI/event through ViewModel/use case/repository to storage or network and back.
2. Check lifecycle, cancellation, retries, concurrency, stale cache and repeated requests where relevant.
3. Compare with a known-good neighboring implementation or previous behavior.
4. Identify the narrowest responsible layer and possible regressions.

## 3. Fix
1. Prefer the smallest change that corrects the cause.
2. Preserve public contracts and unrelated behavior.
3. Add a regression test when the behavior is testable and the project has an appropriate test layer.
4. Do not hide failures with broad catches, fake values, suppressed exceptions or weakened assertions.

## 4. Verify
1. Confirm the regression test fails before the fix when practical, then passes after it.
2. Run the relevant module tests and quality checks.
3. Inspect the final diff and adjacent call sites.
4. For device/network/player issues, state what was and was not reproduced in a real environment.

## Completion
Report root cause, fix, regression coverage, executed checks and remaining uncertainty. Never say "fixed" when only a plausible patch was written but the behavior was not verified.
