# ADR 0001: Four Maven modules

Status: accepted

## Context

The application has rules for sections and pages, saving to files, a window, and startup code.
Packages alone would separate them only by agreement. If the window module also did the wiring,
it would have to depend on `storage` and would see its classes and Jackson.

## Decision

- `core` depends on no module.
- `storage` depends on `core`, `desktop` depends on `core`. They do not see each other.
- `app` depends on all three. It starts the application, reads config and wires the modules.
  It is separate so that only it needs both `storage` and `desktop`.

## Consequences

- The build guards the boundary: if JavaFX gets into `core`, or `storage` or Jackson
  gets into `desktop`, the project does not compile.
- `app` sees everything, so "no business rules and no UI elements in `app`" remains a rule.
- Downside: more pom files, and one feature often touches several modules.
