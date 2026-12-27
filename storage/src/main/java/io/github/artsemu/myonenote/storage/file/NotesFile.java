package io.github.artsemu.myonenote.storage.file;

import io.github.artsemu.myonenote.core.model.NoteColor;
import io.github.artsemu.myonenote.core.model.Page;
import io.github.artsemu.myonenote.core.model.Section;
import io.github.artsemu.myonenote.core.repository.SectionWithPages;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

/** The content of the notes file: the names and the order of the fields here are the file format. */
record NotesFile(
        int schemaVersion,
        @JsonSetter(nulls = Nulls.FAIL, contentNulls = Nulls.FAIL) List<SectionEntry> sections) {

    static final int SCHEMA_VERSION = 1;

    record SectionEntry(
            String id,
            String name,
            NoteColor color,
            @JsonSetter(nulls = Nulls.FAIL, contentNulls = Nulls.FAIL) List<PageEntry> pages) {
    }

    /** @param color null if the page is shown in the section color */
    record PageEntry(String id, NoteColor color, String text) {
    }

    static NotesFile of(List<SectionWithPages> sections) {
        return new NotesFile(SCHEMA_VERSION, sections.stream().map(NotesFile::toEntry).toList());
    }

    /** @throws IllegalArgumentException if two sections or two pages have the same id */
    List<SectionWithPages> toSections() {
        Set<String> sectionIds = new HashSet<>();
        Set<String> pageIds = new HashSet<>();
        for (SectionEntry section : sections) {
            requireNew(sectionIds, section.id(), "section");
            for (PageEntry page : section.pages()) {
                requireNew(pageIds, page.id(), "page");
            }
        }
        return sections.stream().map(NotesFile::toSection).toList();
    }

    /** Pages are found by id among all sections, so a repeated id would change the wrong page. */
    private static void requireNew(Set<String> ids, String id, String kind) {
        if (!ids.add(id)) {
            throw new IllegalArgumentException("Two " + kind + "s have the same id " + id);
        }
    }

    private static SectionEntry toEntry(SectionWithPages content) {
        Section section = content.section();
        return new SectionEntry(section.id(), section.name(), section.color(), content.pages().stream()
                .map(page -> new PageEntry(page.id(), page.color(), page.text()))
                .toList());
    }

    private static SectionWithPages toSection(SectionEntry entry) {
        return new SectionWithPages(
                new Section(entry.id(), entry.name(), entry.color()),
                entry.pages().stream()
                        .map(page -> new Page(page.id(), page.text(), page.color()))
                        .toList());
    }
}
