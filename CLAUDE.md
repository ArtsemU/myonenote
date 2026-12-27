# MyOneNote: rules for the AI agent

## Project

- Desktop notes application: sections and pages, plain text. Java 21, Maven, JavaFX.
- Spec and use cases: `docs/mvp-spec.md`. Versions and order of work: `docs/roadmap.md`. Decisions: `docs/adr/`.
- Version in progress: **v2 and v3, feature by feature**.
- Build, from the project root: `mvn clean verify`
- Run, from the project root: `mvn compile exec:java`

## Architecture

- Four modules. `core` depends on none, `storage` -> `core`, `desktop` -> `core`, `app` -> all three.
- `core` knows nothing about the screen, files, JavaFX or Jackson.
- `desktop` changes data only through `NoteService`.
- `desktop` does not see `storage` or Jackson. Do not add such a dependency to its `pom.xml`.
- `app` starts the application, reads config and wires the modules. No business rules and no UI elements in it.
- Numbers and appearance go to config, rules go to code. The split is in the spec, "Config and code".
- Create a custom exception only when some code handles it separately. For a programming error use a standard one.
- Library and plugin versions are defined only in the root `pom.xml`.
- Each `package-info.java` says what must not be in the package. Follow it.

## Workflow

- Work only on the current version, do not run ahead. New ideas go to the report, not to the code.
- Before working, look at what is actually in the code. Do not rely on memory.
- Before you write that something is missing or not covered, search the project
  for it and name the search in the report.
- Ask for permission before: adding a dependency, changing the module structure, deleting a file.
- Git is read-only for you: status, diff, log, show, blame, ls-files, rev-parse.
  The user makes all other Git changes. Do not work around blocked commands.
- If something is unclear or contradicts the spec, ask. Do not guess.
- Do not change `docs/mvp-spec.md` or `docs/roadmap.md` unless asked to.
- The user fills in `docs/journal.md`. Do not write to it.

## Tests

- Write tests together with the code.
- Derive a test from the use case, not from the finished implementation.
- Put the use case number in the test name if there is one.
- Never weaken, disable or delete a test to make the build pass.
- Tests never touch the `data/` folder with real notes. Use a temporary folder.

## Language

- Everything in the repository is in English: code, comments, documentation, commit messages, UI texts.
- Chat replies and reports to the user are in Russian.

## Out of scope

- Security, load, login and accounts. Do not suggest or add them.

## Report

After every task, write a report in Russian, 20 lines at most in total:

1. **Done:** what changed, up to 5 lines. No file trees, no file contents.
2. **Decided on my own:** only what the user may disagree with.
3. **Verified:** command and result, one line per check.
4. **Doubts:** everything not verified or risky. Never drop this to save space.
5. **Main idea:** 2-3 lines in plain words.

No tables. Skip a section if it is empty, except "Doubts": write "none".
Give details only when the user asks.

After the report, stop and wait.
