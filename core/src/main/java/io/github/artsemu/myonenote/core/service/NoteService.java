package io.github.artsemu.myonenote.core.service;

import io.github.artsemu.myonenote.core.model.InvalidSectionException;
import io.github.artsemu.myonenote.core.model.Limits;
import io.github.artsemu.myonenote.core.model.NoteColor;
import io.github.artsemu.myonenote.core.model.Page;
import io.github.artsemu.myonenote.core.model.Section;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Holds the sections and their pages. The only way to change them.
 *
 * <p>Checks the limits. The rules that do not depend on config are checked by {@link Section}
 * and {@link Page}.
 * Each operation checks only the limit it can break, so existing data stays usable
 * when a configured limit is lowered.
 */
public class NoteService {

    private static final NoteColor NEW_SECTION_COLOR = NoteColor.RED;
    private static final String CUT_MARK = "\u2026";

    private final Clock clock;
    private final Limits limits;
    private final List<Section> sections = new ArrayList<>();
    /** Pages in creation order by section id. Every section has an entry, even without pages. */
    private final Map<String, List<Page>> pages = new HashMap<>();

    public NoteService(Clock clock, Limits limits) {
        this.clock = Objects.requireNonNull(clock);
        this.limits = Objects.requireNonNull(limits);
    }

    /** Tells whether the limit allows one more section. */
    public boolean canCreateSection() {
        return sections.size() < limits.maxSections();
    }

    /**
     * Creates a section at the end of the list.
     *
     * @throws OperationRefusedException if there are already as many sections as allowed,
     *         or the name is empty or too long after trimming
     */
    public Section createSection(String name) {
        if (!canCreateSection()) {
            throw new OperationRefusedException(
                    "There can be at most " + limits.maxSections() + " sections");
        }
        Section section = refuseIfInvalid(() -> new Section(
                UUID.randomUUID().toString(), name, NEW_SECTION_COLOR, nextCreationDate()));
        checkNameLength(section);
        sections.add(section);
        pages.put(section.id(), new ArrayList<>());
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
     * @throws OperationRefusedException if the id is unknown
     */
    public void changeSectionColor(String id, NoteColor color) {
        int index = indexOf(id);
        sections.set(index, sections.get(index).withColor(color));
    }

    /**
     * Deletes a section with all its pages. The order of the remaining sections does not change.
     *
     * @throws OperationRefusedException if there is no section with this id
     */
    public void deleteSection(String id) {
        sections.remove(indexOf(id));
        pages.remove(id);
    }

    /** Returns a read-only snapshot of the sections in creation order. */
    public List<Section> sections() {
        return List.copyOf(sections);
    }

    /**
     * Tells whether the limit allows one more page in the section.
     *
     * @throws OperationRefusedException if there is no section with this id
     */
    public boolean canCreatePage(String sectionId) {
        return pagesOf(sectionId).size() < limits.maxPages();
    }

    /**
     * Creates an empty page at the end of the section.
     *
     * @throws OperationRefusedException if the section already has as many pages as allowed,
     *         or the section id is unknown
     */
    public Page createPage(String sectionId) {
        if (!canCreatePage(sectionId)) {
            throw new OperationRefusedException(
                    "There can be at most " + limits.maxPages() + " pages in a section");
        }
        Page page = new Page(UUID.randomUUID().toString(), "");
        pagesOf(sectionId).add(page);
        return page;
    }

    /**
     * Returns a read-only snapshot of the pages of a section in creation order.
     *
     * @throws OperationRefusedException if there is no section with this id
     */
    public List<Page> pages(String sectionId) {
        return List.copyOf(pagesOf(sectionId));
    }

    /** @throws OperationRefusedException if there is no page with this id */
    public Page page(String id) {
        for (List<Page> sectionPages : pages.values()) {
            for (Page page : sectionPages) {
                if (page.id().equals(id)) {
                    return page;
                }
            }
        }
        throw new OperationRefusedException("There is no page with id " + id);
    }

    /**
     * Replaces the text of a page. The text is stored exactly as given.
     *
     * @throws OperationRefusedException if there is no page with this id
     */
    public void changePageText(String id, String text) {
        Page page = page(id);
        Page changed = page.withText(text);
        for (List<Page> sectionPages : pages.values()) {
            sectionPages.replaceAll(current -> current.equals(page) ? changed : current);
        }
    }

    /** Returns the title for the list: a title above the limit is cut to the limit and gets an ellipsis. */
    public String listTitle(Page page) {
        String title = page.title();
        if (length(title) <= limits.maxTitleLength()) {
            return title;
        }
        return title.substring(0, title.offsetByCodePoints(0, limits.maxTitleLength())) + CUT_MARK;
    }

    private List<Page> pagesOf(String sectionId) {
        return pages.get(sections.get(indexOf(sectionId)).id());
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
    private static int length(String text) {
        return text.codePointCount(0, text.length());
    }

    private void checkNameLength(Section section) {
        if (length(section.name()) > limits.maxNameLength()) {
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
