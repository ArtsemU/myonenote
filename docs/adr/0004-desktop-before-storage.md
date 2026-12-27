# ADR 0004: Desktop before storage

Status: accepted

## Context

After `core` (v2), either the UI or the storage can be built next.

## Decision

The UI is built in v3 with data in memory. Storage is built in v4.

## Consequences

- The UI is visible as early as v3.
- Usability problems and mistakes in `core` show up before the file format is fixed.
- Downside: in v3 the data is lost on close, so real notes cannot be kept until v4.
