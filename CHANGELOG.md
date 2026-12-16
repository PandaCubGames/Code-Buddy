# Changelog

All notable changes to this project are documented here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and the project uses [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Commit and push reactions: the buddy celebrates a successful commit from the IDE commit flow and an IDE Git push that sends something, with new `commit1`/`commit2` and `push1`/`push2` frames in every skin. VCS and Git support stay optional dependencies.
- Plugin base: a character drawn on top of the IDE window that reacts to typing, running processes, debug sessions and breakpoint pauses, and detects Unity and Godot projects.
- Skins: Panda Cub and Pandracula, selectable in the settings.
- License: GPL-3.0-or-later (`LICENSE`, SPDX headers), license rules for dependencies and bundled content, and `ATTRIBUTION.md`.
- Project rules (`AGENTS.md`, imported by `CLAUDE.md`): branch-per-change workflow, owner-only merges, SemVer, Conventional Commits, signed commits, open source hygiene and testing rules.
- Commitizen (`.cz.toml`), pre-commit hooks (`.pre-commit-config.yaml`) with secret scanning, and the commit-lint CI workflow.
- ktlint and warnings-as-errors for Kotlin, run by the hooks.
- OpenSpec workflow for Claude Code and Codex, with the `spec-writer` and `spec-implementer` subagents, `scripts/setup-dev.sh` and `docs/codex-setup.md`.
- `VERSION` file and this changelog.
