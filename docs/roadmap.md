# MyOneNote: roadmap

Updated: 2026-12-27. MVP scope and use cases: `mvp-spec.md`.

Main goal: practise working with AI (rules, subagents, skills, prompting). The application is the training ground.

## Modules (Maven)

| Module | Responsibility | Depends on |
|---|---|---|
| core | Sections, pages, limits and rules | Nothing |
| storage | Saving and loading: a folder per section with section.json and .md files | core |
| desktop | Window, sections, pages, editor | core |
| app | Application startup, config reading, wiring of the modules | core, storage and desktop |

Why modules and not just packages: the build guards the boundary. If JavaFX gets into core, or storage or Jackson gets into desktop, the project does not compile.

Cost: more pom files, and one feature often touches several modules.

## Versions

| Version | What we build | What we practise with AI |
|---|---|---|
| v1. Skeleton | Four modules, packages without classes (only package-info.java), CLAUDE.md, constraints, spec, roadmap and ADRs. Finale: push to Git | Rules and context |
| v2. Core | Sections and pages: create, rename, delete, color, limits. Covered by tests | "Write a test" skill, reviewer subagent |
| v3. Desktop | First UI: three areas, colors, breadcrumbs. Data lives in memory and is lost on close | "Add a feature" skill, splitting a version into 3-4 prompts |
| v4. Storage | Storage in the project folder, autosave, "Save section" and "Save all sections", protection against file corruption and a second instance | The agent plans first, codes after approval |
| v5. MVP finale | Tray, always on top, Windows build, bug fixing | Tester subagent working from the use cases, journal review and rule cleanup |

After the MVP: calendar, kanban, Markdown and Mermaid display, search, Android.

## When a version is closed

The build and tests are green, Arty has checked it by hand, there is a journal entry, and Git has a tag. New ideas that come up mid-version go to later versions.

## Decision: v2 and v3 go feature by feature

- Order: window with sections, section actions, then pages (core first, then UI). UI tests and the reviewer check come after that.
- Why: the UI is visible as early as possible, and every feature is checked by hand right away.
- Cost: until the UI tests exist, UI mistakes are caught only by hand. Unit tests for core are still written together with the code.

## Decision: Desktop before Storage

- Why: the UI is visible as early as v3, so its usability and mistakes in core show up before the file format is fixed.
- Cost: real notes cannot be kept until v4.

## Decision: sections and pages instead of a tree of arbitrary depth

- Why: core, UI and tests are simpler; no cycle checks or drag and drop are needed.
- Cost: if nesting is needed later, core, the file format and the UI will have to change.

## Decision: one section is one folder

- Why: a section can be saved separately, a failure in one does not break the others, and the texts open in any editor.
- Cost: more files than with a single JSON, and the order of writes has to be controlled.
- Why JSON for section data: it is readable by eye, easy to compare in tests, and Jackson supports it out of the box.
- Cost of JSON: a manual edit can break the file, so a corrupted file must be handled.

## Decision: English in the repository

Code, comments, documentation, prompts, commit messages and UI texts are in English. Discussions and agent reports are in Russian.

## Out of scope

Security, load, login and accounts.
