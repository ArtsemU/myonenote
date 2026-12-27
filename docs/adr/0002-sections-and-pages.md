# ADR 0002: Only sections and pages

Status: accepted

## Context

Notes need some structure. The alternative was a tree of arbitrary depth.

## Decision

Exactly two levels: a list of sections, and pages inside each section.
A page always belongs to exactly one section. There is no "project" or "notebook" above sections.
The two levels are fixed in code, not in config.

## Consequences

- `core`, the UI and the tests are simpler.
- No cycle checks and no drag and drop are needed.
- Downside: if nesting is needed later, `core`, the file format and the UI will have to change.
