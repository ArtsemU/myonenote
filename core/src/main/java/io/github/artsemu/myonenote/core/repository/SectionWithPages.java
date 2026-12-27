package io.github.artsemu.myonenote.core.repository;

import io.github.artsemu.myonenote.core.model.Page;
import io.github.artsemu.myonenote.core.model.Section;

import java.util.List;
import java.util.Objects;

/**
 * A section together with its pages, as it is saved and loaded. Immutable.
 *
 * @param pages in the order on the screen, can be empty
 */
public record SectionWithPages(Section section, List<Page> pages) {

    public SectionWithPages {
        Objects.requireNonNull(section);
        pages = List.copyOf(pages);
    }
}
