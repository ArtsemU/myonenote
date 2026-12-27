package io.github.artsemu.myonenote.core.model;

import java.time.Instant;

/**
 * A section of notes. Immutable, so holding one does not allow changing the data.
 * Checks itself: an invalid section cannot be created anywhere. Limits from config
 * are not checked here, they belong to NoteService.
 *
 * @param id required
 * @param name trimmed on creation, must not be empty
 * @param color required
 * @param createdAt required
 */
public record Section(String id, String name, NoteColor color, Instant createdAt) {

    /**
     * @throws InvalidSectionException if the name is empty
     * @throws IllegalArgumentException if the id, the color or the creation date is missing, which is a bug in code
     */
    public Section {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Section id is required");
        }
        name = name == null ? "" : name.strip();
        if (name.isEmpty()) {
            throw new InvalidSectionException("Section name must not be empty");
        }
        if (color == null) {
            throw new IllegalArgumentException("Section color is required");
        }
        if (createdAt == null) {
            throw new IllegalArgumentException("Section creation date is required");
        }
    }

    public Section withName(String newName) {
        return new Section(id, newName, color, createdAt);
    }

    public Section withColor(NoteColor newColor) {
        return new Section(id, name, newColor, createdAt);
    }
}
