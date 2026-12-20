# GitHub security hardening

This checklist is repository-owner configuration. Workflow files alone cannot enforce branch protection.

## Ruleset for `main`

In **Settings → Rules → Rulesets**, create an active branch ruleset targeting `main`:

- Require a pull request before merging; require at least one approval if another trusted reviewer is available.
- Require these checks: `Commit policy`, `Code quality`, `Secret scan`, `Privacy check`, and `Build optimized APK`.
- Require branches to be up to date before merging.
- Require linear history.
- Block force pushes and branch deletion.
- Disable bypass for administrators and other roles unless there is a documented emergency process.

In **Settings → General → Pull Requests**, enable squash merging only and disable merge commits/rebase merging.

Do not mark a skipped build as a passing build in local policy. The workflow may skip the Android build for docs-only changes; GitHub treats skipped required workflows as successful, so keep the lightweight privacy/commit/security jobs independent and always running.

## Repository security settings

In **Settings → Code security and analysis**, enable where available:

- Dependency graph.
- Dependabot alerts and security updates.
- Secret scanning and push protection.
- Code scanning / CodeQL (if available for the repository plan).
- Private vulnerability reporting.

The repository includes `.github/dependabot.yml`, Gitleaks CI, a privacy scanner, and `SECURITY.md`; these complement, but do not replace, the GitHub settings above.

## Public dashboard

GitHub Pages is public. The dashboard only reads public repository metadata and contains no private input form. Enable it only after reviewing the generated site:

**Settings → Pages → Build and deployment → Source: GitHub Actions**.

Keep private wishes, TODOs, user data, local paths, credentials, internal notes, and incident details in a private workspace. Never copy them into public issues, PRs, Pages, Actions logs, artifacts, or release notes.

## Historical exposure

Deleting a file from the current tree or adding it to `.gitignore` does not remove old Git blobs. The full privacy audit checks every fetched branch and tag. If it reports a historical local path, remove it from current refs and plan a coordinated history rewrite only after checking open PRs, tags, forks, clones, and release artifacts. Rotate any exposed credential before rewriting history.
