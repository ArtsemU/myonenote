package io.github.artsemu.myonenote.core.model;

/**
 * A page of notes. Immutable, so holding one does not allow changing the data.
 * NoteService knows which section it belongs to.
 *
 * @param id required
 * @param text kept exactly as given, can be empty
 * @param color own color, or null if the page is shown in the section color
 */
public record Page(String id, String text, NoteColor color) {

    private static final String UNTITLED = "Untitled";

    /** @throws IllegalArgumentException if the id or the text is missing, which is a bug in code */
    public Page {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Page id is required");
        }
        if (text == null) {
            throw new IllegalArgumentException("Page text is required");
        }
    }

    /** Creates a page without its own color. */
    public Page(String id, String text) {
        this(id, text, null);
    }

    /** Returns the first line of the text, trimmed, or "Untitled" if it is blank. */
    public String title() {
        String firstLine = text.lines().findFirst().orElse("").strip();
        return firstLine.isEmpty() ? UNTITLED : firstLine;
    }

    public Page withText(String newText) {
        return new Page(id, newText, color);
    }

    /** @param newColor null removes the own color */
    public Page withColor(NoteColor newColor) {
        return new Page(id, text, newColor);
    }
}
