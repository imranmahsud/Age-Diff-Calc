# Repository Agent Rules

## 1. Read State Before Source
- Before reading or decoding source files to understand what this project does or what has already been built, read `PROJECT_STATE.md` at the repository root.
- Only read specific source files when you need exact lines to edit or verify a change.

## 2. Mandatory Post-Command Update Rule
- **After every user command or change in this project** (code edits, UI/logic changes, test additions, builds/APKs, dependency/config updates, or git commits), update `PROJECT_STATE.md` before finishing your response:
  1. Update any affected sections (`Features & UI Behavior`, `Architecture & File Map`, `Design Invariants & Edge Cases`, `Working Tree & Release Status`).
  2. Prepend a concise entry to `## 6. Change Log` with the date, what changed, files touched, and verification/test results.
- Keep `PROJECT_STATE.md` accurate, concise, and free of speculation—record only observed behavior and verified command results.
