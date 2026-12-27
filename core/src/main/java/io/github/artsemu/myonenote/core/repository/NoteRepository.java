package io.github.artsemu.myonenote.core.repository;

import java.util.List;

/** Keeps all notes between runs of the application. Does not apply the limits from config. */
public interface NoteRepository {

    /**
     * Returns all sections in the order they were saved in, or an empty list if nothing was saved yet.
     *
     * @throws StorageException if the saved data cannot be read or is invalid. The data is not changed
     */
    List<SectionWithPages> load();

    /**
     * Replaces everything saved before with the given sections, keeping their order.
     *
     * @throws StorageException if saving failed. The data saved before stays whole
     */
    void save(List<SectionWithPages> sections);
}
