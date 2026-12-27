# ADR 0003: One section is one folder

Status: replaced by ADR 0005 (`0005-one-notes-file.md`), never implemented

## Context

Notes are stored in files inside the project folder. The alternative was a single JSON file.

## Decision

- `data/<section id>/section.json`: name, color, creation date, ordered list of pages with their colors, schema version.
- `data/<section id>/<page id>.md`: page text.
- There is no global index. Sections are ordered by creation date.

## Consequences

- A section can be saved separately.
- A failure in one section does not break the others.
- The texts open in any editor.
- Downside: more files than with a single JSON.
- Downside: the order of writes has to be controlled. On creation the page is written first,
  then `section.json`; on deletion `section.json` is written first, then the page is removed.
- Why JSON: it is readable by eye, easy to compare in tests, and Jackson supports it out of the box.
- Downside of JSON: a manual edit can break the file, so a corrupted file must be handled.
