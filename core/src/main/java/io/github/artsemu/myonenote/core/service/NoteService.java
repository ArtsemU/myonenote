package io.github.artsemu.myonenote.core.service;

import io.github.artsemu.myonenote.core.model.InvalidSectionException;
import io.github.artsemu.myonenote.core.model.Limits;
import io.github.artsemu.myonenote.core.model.Section;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Holds the list of sections. The only way to change it.
 *
 * <p>Checks the limits. The rules that do not depend on config are checked by {@link Section}.
 * Each operation checks only the limit it can break, so existing data stays usable
 * when a configured limit is lowered.
 */
public class NoteService {

    private static final int FIRST_PALETTE_COLOR = 0;

    private final Clock clock;
    private final Limits limits;
    private final List<Section> sections = new ArrayList<>();

    public NoteService(Clock clock, Limits limits) {
        this.clock = Objects.requireNonNull(clock);
        this.limits = Objects.requireNonNull(limits);
    }

    /**
     * Creates a section at the end of the list.
     *
     * @throws OperationRefusedException if there are already as many sections as allowed,
     *         or the name is empty or too long after trimming
     */
    public Section createSection(String name) {
        if (sections.size() >= limits.maxSections()) {
            throw new OperationRefusedException(
                    "There can be at most " + limits.maxSections() + " sections");
        }
        Section section = refuseIfInvalid(() -> new Section(
                UUID.randomUUID().toString(), name, FIRST_PALETTE_COLOR, nextCreationDate()));
        checkNameLength(section);
        sections.add(section);
        return section;
    }

    /**
     * Renames a section. The name rules are the same as on creation.
     *
     * @throws OperationRefusedException if the name is empty or too long after trimming,
     *         or the id is unknown
     */
    public void renameSection(String id, String newName) {
        int index = indexOf(id);
        Section renamed = refuseIfInvalid(() -> sections.get(index).withName(newName));
        checkNameLength(renamed);
        sections.set(index, renamed);
    }

    /**
     * Changes the color of a section.
     *
     * @param color index in the palette, starting from 0
     * @throws OperationRefusedException if the color is outside the palette or the id is unknown
     */
    public void changeSectionColor(String id, int color) {
        int index = indexOf(id);
        Section recolored = refuseIfInvalid(() -> sections.get(index).withColor(color));
        if (color >= limits.paletteSize()) {
            throw new OperationRefusedException(
                    "The palette has only " + limits.paletteSize() + " colors");
        }
        sections.set(index, recolored);
    }

    /**
     * Deletes a section. The order of the remaining sections does not change.
     *
     * @throws OperationRefusedException if there is no section with this id
     */
    public void deleteSection(String id) {
        sections.remove(indexOf(id));
    }

    /** Returns a read-only snapshot of the sections in creation order. */
    public List<Section> sections() {
        return List.copyOf(sections);
    }

    private int indexOf(String id) {
        for (int i = 0; i < sections.size(); i++) {
            if (sections.get(i).id().equals(id)) {
                return i;
            }
        }
        throw new OperationRefusedException("There is no section with id " + id);
    }

    /** Turns a broken section rule into a refusal with the same reason. Bugs in code pass through. */
    private static Section refuseIfInvalid(Supplier<Section> change) {
        try {
            return change.get();
        } catch (InvalidSectionException e) {
            throw new OperationRefusedException(e.getMessage(), e);
        }
    }

    /** Counts characters, not Java chars: an emoji outside the basic plane is one character. */
    private void checkNameLength(Section section) {
        String name = section.name();
        if (name.codePointCount(0, name.length()) > limits.maxNameLength()) {
            throw new OperationRefusedException(
                    "Section name must be at most " + limits.maxNameLength() + " characters");
        }
    }

    /** Sections are ordered by creation date, so the last one has the latest date. */
    private Instant nextCreationDate() {
        Instant now = clock.instant();
        if (sections.isEmpty()) {
            return now;
        }
        Instant latest = sections.get(sections.size() - 1).createdAt();
        return now.isAfter(latest) ? now : latest.plusNanos(1);
    }
}
