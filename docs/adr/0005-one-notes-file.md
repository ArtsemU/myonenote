# ADR 0005: One notes file

Status: accepted. Replaces ADR 0003.

## Context

ADR 0003 planned a folder per section with `section.json` and a file per page. It was never implemented.
It needed a controlled order of writes, creation dates for sorting and rules for partly damaged data.
The data is small: 3 sections with 10 pages.

## Decision

- Everything is in one file, `data/notes.json`: the schema version and the list of sections with their pages.
- There are two operations: load everything and save everything.
- The order in the file is the order on the screen. Sections have no creation date.
- The file is written through a temporary file that then replaces the original.
- A file that cannot be read or is invalid is an error. It is not changed, and nothing is loaded partly.

## Consequences

- One atomic replacement: the file is either the old one or the new one, never a mix.
- No sorting and no order of writes to control.
- Why JSON: it is readable by eye, Jackson supports it, and no parser has to be written.
- Downside: if the file is damaged, all notes are unavailable until it is fixed by hand.
- Downside: page texts cannot be opened as separate files.
- Downside: every save writes all notes, even if one letter has changed.
