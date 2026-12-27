# MyOneNote: MVP spec

Updated: 2026-12-27. Status: accepted as a working version, adjusted as we go.

## Structure

List of sections → Pages. There is no deeper nesting.

- The application shows the list of sections right away. There is no separate "project" or "notebook" entity above them.
- At most 3 sections, at most 10 pages in each section.
- A page always belongs to exactly one section. A page without a section is forbidden.
- A page is plain text, shown without formatting.
- The first line of a page is its title.
- The list shows up to 20 characters of the title, then an ellipsis. The text itself is not truncated.
- An empty first line is shown as "Untitled".
- A section name is up to 20 characters. Two sections may have the same name.
- A new section is RED.
- A section and a page have one of 10 named colors: RED, ORANGE, YELLOW, LIME, GREEN, TEAL, SKY, BLUE, PURPLE, PINK. A page without its own color is shown in the section color.
- Order is the order of creation. There is no sorting and no drag and drop.

## Screen

Three areas from left to right: sections, pages of the selected section, text. Breadcrumbs are at the top, above the text.

The window can be resized, maximized and minimized like any Windows window. The target screen is Full HD.

- Starting size: 1440×800 including the frame. Fits at 100% and 125% Windows scaling.
- Minimum size: 900×600.
- Sections: 220, pages: 280 at any window size, the remaining width is text.
- A long list or text scrolls inside its own area.
- The window size is not remembered between starts. Compact mode: revisit in v5.

Text is #222222. Its contrast is at least 4.5 on every palette color. The text color is in the config.

## Use cases

| No. | User action | Result | Edge case |
|---|---|---|---|
| UC-1 | Opens the application | Sees sections, pages and text. No login | No data: an empty screen with a "Create section" button |
| UC-2 | Creates a section | Enters a name, the section appears at the end of the list | Already 3 sections: the button is disabled, a hint explains why |
| UC-3 | Renames a section | The new name is visible in the list and the breadcrumbs | An empty name is rejected |
| UC-4 | Creates a page in the selected section | An empty page at the end of the list, the cursor is in the text | No section selected or already 10 pages: the button is disabled, a hint explains why |
| UC-5 | Types text | The text is kept in memory and saved by the next autosave, the title in the list follows the first line | Empty first line: the list shows "Untitled" |
| UC-6 | Switches to another page | The other page opens | The text of the previous page is kept |
| UC-7 | Changes the color of a section or a page | The palette color is visible in the list immediately | Page color is reset: the section color is shown |
| UC-8 | Deletes the current page | After confirmation the page is deleted and a neighboring page opens | It was the last page: the section is empty, no text is shown |
| UC-9 | Deletes a section | After a confirmation that shows the number of pages, the section and all its pages are deleted | It was the last section: an empty screen with a "Create section" button |
| UC-10 | Clicks the section in the breadcrumbs | The first page of the section opens | The first page is already open: nothing changes |
| UC-11 | Closes the application | Everything is saved without a question, the data is there on the next start | Saving failed: an error message with "Cancel" (default) and "Close without saving" |
| UC-12 | Clicks "Save" | All sections and pages are saved immediately | Saving failed: an error message, the data stays in memory |

## Saving

- There is one save operation: it writes all sections and pages.
- It runs when the user clicks "Save", every N minutes (N is in the config) and on close, without a question.
- Autosave writes only if something has changed since the last save.
- If saving fails, the data stays in memory and an error message is shown. The next autosave tries again.
- The file is small, so it is written directly, without a background thread.

## Storage

- Everything is in one file inside the project folder: `data/notes.json`. It is opened automatically at startup. There is no "Open" and no "Save as".
- The file contains the schema version and the list of sections. Each section contains its id, name, color name and the list of its pages. Each page contains its id, color name or null, and text.
- The order in the file is the order on the screen. There are no creation dates and no sorting.
- No file: the application starts empty.
- The file cannot be read or is invalid: the application does not start, shows the file and the reason, and does not change the file. There is no partial loading and no recovery.
- The file is written through a temporary file that then replaces the original.
- `data/` is in .gitignore so that personal notes do not end up in Git.
- Only one instance of the application runs at a time.

## Config and code

In `config/app.properties`:

- maximum sections: 3
- maximum pages per section: 10
- title length in the list and section name length: 20
- autosave interval: 1 minute
- a shade for every color name: color.RED=#F5A3A3 and so on
- data folder: data
- starting window size: 1440×800, minimum window size: 900×600

If the config file or a value is missing or invalid, the application does not start and shows which value is wrong. There are no hidden default values in code. Every color name must have a shade.

In code:

- two levels: section and page
- the list of color names
- a page exists only inside a section
- deleting a section deletes its pages
- order of creation
- the first line is the title
- file format

Rules that do not depend on config are checked by the model itself, so an invalid section or page cannot be created anywhere. Limits from config are checked by NoteService.

If a configured limit is lower than what already exists, the data stays untouched and only creating new items is blocked.

## Modules

```mermaid
flowchart LR
  app --> desktop
  app --> storage
  app --> core
  desktop --> core
  storage --> core
```

- core: Section, Page, NoteService (holds the list of sections, the only entry point for the UI), Limits, the NoteRepository interface: load everything, save everything.
- storage: implementation of NoteRepository, file format, safe writing.
- desktop: a window with three areas, breadcrumbs, color picker, confirmations, autosave. Does not see storage or Jackson.
- app: entry point, config reading, wiring of the other modules. Contains no business rules and no UI elements.

## Tests

| Level | What we check | Tool | Since version |
|---|---|---|---|
| Unit | core: limits, no page without a section, deleting a section with its pages, color, title | JUnit 5 | v2 |
| UI | desktop: 4-5 main scenarios from the use cases | TestFX | v3 |
| Integration | storage: real files in a temporary folder, loading after saving, an unreadable file | JUnit 5 | v4 |
| Manual | Appearance, usability, colors | Arty, following the use cases | v3 |

- UI tests run with a separate command, the regular build does not wait for them.
- Every UI element used by a test has a permanent id.
- A test is derived from the use case, not from the finished code. The test name contains the use case number if there is one.
- Tests never touch the data folder with real notes.

## Mermaid

- In the project documentation: since v1.
- In the application: in the MVP, diagram code can be kept as plain text. Rendering comes after the MVP, together with Markdown display.

## Out of MVP

Calendar, kanban and dashboard, nesting deeper than a page, sorting, drag and drop, search, formatting, images, global hotkey, login, security, load, Android.
