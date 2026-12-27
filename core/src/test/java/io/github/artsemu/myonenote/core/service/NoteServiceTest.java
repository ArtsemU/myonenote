package io.github.artsemu.myonenote.core.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.artsemu.myonenote.core.model.Limits;
import io.github.artsemu.myonenote.core.model.NoteColor;
import io.github.artsemu.myonenote.core.model.Page;
import io.github.artsemu.myonenote.core.model.Section;
import io.github.artsemu.myonenote.core.repository.NoteRepository;
import io.github.artsemu.myonenote.core.repository.SectionWithPages;
import io.github.artsemu.myonenote.core.repository.StorageException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class NoteServiceTest {

    private static final int MAX_SECTIONS = 4;
    private static final int MAX_NAME_LENGTH = 20;
    private static final int MAX_PAGES = 3;
    private static final int MAX_TITLE_LENGTH = 10;

    private static final Limits LIMITS = new Limits(MAX_SECTIONS, MAX_NAME_LENGTH, MAX_PAGES, MAX_TITLE_LENGTH);

    private final MemoryRepository repository = new MemoryRepository();
    private final NoteService service = new NoteService(LIMITS, repository);

    @Test
    void uc2_newSectionAppearsAtTheEndOfTheList() {
        service.createSection("Work");
        service.createSection("Home");
        service.createSection("Archive");

        assertEquals(List.of("Work", "Home", "Archive"), sectionNames());
    }

    @Test
    void uc2_newSectionHasIdAndName() {
        Section section = service.createSection("Work");

        assertFalse(section.id().isBlank());
        assertEquals("Work", section.name());
        assertEquals(List.of(section), service.sections());
    }

    @Test
    void uc2_sectionsWithTheSameNameHaveDifferentIds() {
        Section first = service.createSection("Work");
        Section second = service.createSection("Work");

        assertNotEquals(first.id(), second.id());
    }

    @Test
    void uc2_nameIsTrimmed() {
        service.createSection(" \t My work \n");

        assertEquals(List.of("My work"), sectionNames());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", " \t\n "})
    void uc2_emptyNameIsRefusedWithReasonAndChangesNothing(String name) {
        service.createSection("Work");
        List<Section> before = service.sections();

        var refusal = assertThrows(OperationRefusedException.class, () -> service.createSection(name));

        assertEquals("Section name must not be empty", refusal.getMessage());
        assertEquals(before, service.sections());
    }

    @Test
    void uc2_sectionAboveTheLimitIsRefusedWithReasonAndChangesNothing() {
        for (int i = 1; i <= MAX_SECTIONS; i++) {
            service.createSection("Section " + i);
        }
        List<Section> before = service.sections();
        assertEquals(MAX_SECTIONS, before.size());

        var refusal = assertThrows(OperationRefusedException.class, () -> service.createSection("Extra"));

        assertEquals("There can be at most 4 sections", refusal.getMessage());
        assertEquals(before, service.sections());
    }

    @Test
    void uc2_sectionCanBeCreatedOnlyBelowTheLimit() {
        for (int i = 1; i <= MAX_SECTIONS; i++) {
            assertTrue(service.canCreateSection(), "before section " + i);
            service.createSection("Section " + i);
        }

        assertFalse(service.canCreateSection());
    }

    @Test
    void uc2_sectionCanBeCreatedAgainAfterADeleteAtTheLimit() {
        for (int i = 1; i <= MAX_SECTIONS; i++) {
            service.createSection("Section " + i);
        }

        service.deleteSection(service.sections().get(0).id());

        assertTrue(service.canCreateSection());
    }

    @Test
    void uc2_creatingWorksAgainAfterADeleteAtTheLimit() {
        for (int i = 1; i <= MAX_SECTIONS; i++) {
            service.createSection("Section " + i);
        }
        service.deleteSection(service.sections().get(0).id());

        service.createSection("Extra");

        assertEquals(List.of("Section 2", "Section 3", "Section 4", "Extra"), sectionNames());
    }

    @Test
    void uc2_longestAllowedNameIsAcceptedAndLengthIsCountedAfterTrimming() {
        String longest = "a".repeat(MAX_NAME_LENGTH);

        service.createSection("  " + longest + "  ");

        assertEquals(List.of(longest), sectionNames());
    }

    @Test
    void uc2_tooLongNameIsRefusedWithReasonAndChangesNothing() {
        service.createSection("Work");
        List<Section> before = service.sections();

        var refusal = assertThrows(OperationRefusedException.class,
                () -> service.createSection("a".repeat(MAX_NAME_LENGTH + 1)));

        assertEquals("Section name must be at most 20 characters", refusal.getMessage());
        assertEquals(before, service.sections());
    }

    @Test
    void uc2_emojiCountsAsOneCharacterOfTheName() {
        String longest = "\uD83D\uDCD3".repeat(MAX_NAME_LENGTH);

        service.createSection(longest);

        assertEquals(List.of(longest), sectionNames());
        assertThrows(OperationRefusedException.class, () -> service.createSection(longest + "a"));
    }

    @Test
    void bugInCodeIsNotTurnedIntoARefusalAndChangesNothing() {
        Section section = sectionWithPages("Work", 1);
        List<Page> before = service.pages(section.id());
        String pageId = before.get(0).id();

        assertThrowsExactly(IllegalArgumentException.class, () -> service.changeSectionColor(section.id(), null));
        assertThrowsExactly(IllegalArgumentException.class, () -> service.changePageColor(pageId, null));
        assertThrowsExactly(IllegalArgumentException.class, () -> service.changePageText(pageId, null));

        assertEquals(List.of(section), service.sections());
        assertEquals(before, service.pages(section.id()));
    }

    @Test
    void uc3_renamedSectionHasTheNewNameAndKeepsEverythingElse() {
        Section work = service.createSection("Work");
        Section home = service.createSection("Home");
        Section archive = service.createSection("Archive");
        service.changeSectionColor(home.id(), NoteColor.GREEN);

        service.renameSection(home.id(), "Family");

        Section expected = new Section(home.id(), "Family", NoteColor.GREEN);
        assertEquals(List.of(work, expected, archive), service.sections());
    }

    @Test
    void uc3_newNameIsTrimmed() {
        Section section = service.createSection("Work");

        service.renameSection(section.id(), " \t My work \n");

        assertEquals(List.of("My work"), sectionNames());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", " \t\n "})
    void uc3_emptyNewNameIsRefusedWithReasonAndChangesNothing(String newName) {
        Section section = service.createSection("Work");

        var refusal = assertThrows(
                OperationRefusedException.class, () -> service.renameSection(section.id(), newName));

        assertEquals("Section name must not be empty", refusal.getMessage());
        assertEquals(List.of(section), service.sections());
    }

    @Test
    void uc3_longestAllowedNewNameIsAcceptedAndLengthIsCountedAfterTrimming() {
        Section section = service.createSection("Work");
        String longest = "a".repeat(MAX_NAME_LENGTH);

        service.renameSection(section.id(), "  " + longest + "  ");

        assertEquals(List.of(longest), sectionNames());
    }

    @Test
    void uc3_tooLongNewNameIsRefusedWithReasonAndChangesNothing() {
        Section section = service.createSection("Work");

        var refusal = assertThrows(OperationRefusedException.class,
                () -> service.renameSection(section.id(), "a".repeat(MAX_NAME_LENGTH + 1)));

        assertEquals("Section name must be at most 20 characters", refusal.getMessage());
        assertEquals(List.of(section), service.sections());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "unknown"})
    void uc3_renamingAnUnknownIdIsRefusedWithReasonAndChangesNothing(String id) {
        Section section = service.createSection("Work");

        var refusal = assertThrows(OperationRefusedException.class, () -> service.renameSection(id, "Home"));

        assertEquals("There is no section with id " + id, refusal.getMessage());
        assertEquals(List.of(section), service.sections());
    }

    @Test
    void uc2_newSectionIsRed() {
        assertEquals(NoteColor.RED, service.createSection("Work").color());
    }

    @ParameterizedTest
    @EnumSource
    void uc7_recoloredSectionHasTheNewColorAndKeepsEverythingElse(NoteColor color) {
        Section work = service.createSection("Work");
        Section home = service.createSection("Home");
        Section archive = service.createSection("Archive");

        service.changeSectionColor(home.id(), color);

        Section expected = new Section(home.id(), "Home", color);
        assertEquals(List.of(work, expected, archive), service.sections());
    }

    @Test
    void uc7_colorCanBeChangedBackToRed() {
        Section section = service.createSection("Work");
        service.changeSectionColor(section.id(), NoteColor.LIME);

        service.changeSectionColor(section.id(), NoteColor.RED);

        assertEquals(List.of(section), service.sections());
    }

    @Test
    void uc7_missingColorIsABugInCodeAndChangesNothing() {
        Section section = service.createSection("Work");

        var error = assertThrows(
                IllegalArgumentException.class, () -> service.changeSectionColor(section.id(), null));

        assertEquals("Section color is required", error.getMessage());
        assertEquals(List.of(section), service.sections());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "unknown"})
    void uc7_recoloringAnUnknownIdIsRefusedWithReasonAndChangesNothing(String id) {
        Section section = service.createSection("Work");

        var refusal = assertThrows(OperationRefusedException.class, () -> service.changeSectionColor(id, NoteColor.LIME));

        assertEquals("There is no section with id " + id, refusal.getMessage());
        assertEquals(List.of(section), service.sections());
    }

    @Test
    void uc9_deletedSectionDisappearsAndTheOrderOfTheRestIsKept() {
        service.createSection("Work");
        Section home = service.createSection("Home");
        service.createSection("Archive");
        service.createSection("Ideas");

        service.deleteSection(home.id());

        assertEquals(List.of("Work", "Archive", "Ideas"), sectionNames());
    }

    @Test
    void uc9_deletingTheLastRemainingSectionLeavesAnEmptyList() {
        Section section = service.createSection("Work");

        service.deleteSection(section.id());

        assertEquals(List.of(), service.sections());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "unknown"})
    void uc9_deletingAnUnknownIdIsRefusedWithReasonAndChangesNothing(String id) {
        service.createSection("Work");
        service.createSection("Home");
        List<Section> before = service.sections();

        var refusal = assertThrows(OperationRefusedException.class, () -> service.deleteSection(id));

        assertEquals("There is no section with id " + id, refusal.getMessage());
        assertEquals(before, service.sections());
    }

    @Test
    void sectionListCannotBeChangedFromOutside() {
        Section section = service.createSection("Work");
        List<Section> sections = service.sections();

        assertThrows(UnsupportedOperationException.class, () -> sections.add(section));
        assertThrows(UnsupportedOperationException.class, () -> sections.remove(0));
        assertThrows(UnsupportedOperationException.class, () -> sections.set(0, section));
        assertEquals(List.of(section), service.sections());
    }

    @Test
    void earlierListIsNotAffectedByNewSections() {
        List<Section> before = service.sections();

        service.createSection("Work");

        assertEquals(List.of(), before);
    }

    @Test
    void uc4_newPageIsEmptyAndAppearsAtTheEndOfItsSection() {
        Section work = service.createSection("Work");
        Section home = service.createSection("Home");

        Page first = service.createPage(work.id());
        Page second = service.createPage(work.id());

        assertEquals("", first.text());
        assertFalse(first.id().isBlank());
        assertNotEquals(first.id(), second.id());
        assertEquals(List.of(first, second), service.pages(work.id()));
        assertEquals(List.of(), service.pages(home.id()));
    }

    @Test
    void uc4_pageAboveTheLimitIsRefusedWithReasonAndChangesNothing() {
        Section section = sectionWithPages("Work", MAX_PAGES);
        List<Page> before = service.pages(section.id());
        assertEquals(MAX_PAGES, before.size());

        var refusal = assertThrows(OperationRefusedException.class, () -> service.createPage(section.id()));

        assertEquals("There can be at most 3 pages in a section", refusal.getMessage());
        assertEquals(before, service.pages(section.id()));
    }

    @Test
    void uc4_pageCanBeCreatedOnlyBelowTheLimitOfItsSection() {
        Section work = service.createSection("Work");
        Section home = service.createSection("Home");
        for (int i = 1; i <= MAX_PAGES; i++) {
            assertTrue(service.canCreatePage(work.id()), "before page " + i);
            service.createPage(work.id());
        }

        assertFalse(service.canCreatePage(work.id()));
        assertTrue(service.canCreatePage(home.id()));
        Page page = service.createPage(home.id());
        assertEquals(List.of(page), service.pages(home.id()));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "unknown"})
    void uc4_pageInAnUnknownSectionIsRefusedWithReasonAndChangesNothing(String sectionId) {
        Section section = sectionWithPages("Work", 1);
        List<Page> before = service.pages(section.id());
        String reason = "There is no section with id " + sectionId;

        assertRefused(reason, () -> service.createPage(sectionId));
        assertRefused(reason, () -> service.canCreatePage(sectionId));
        assertRefused(reason, () -> service.pages(sectionId));

        assertEquals(List.of(section), service.sections());
        assertEquals(before, service.pages(section.id()));
    }

    @Test
    void uc5_changedTextIsStoredExactlyAndOtherPagesAreKept() {
        Section work = sectionWithPages("Work", 3);
        Section home = sectionWithPages("Home", 1);
        List<Page> before = service.pages(work.id());
        List<Page> homeBefore = service.pages(home.id());
        String text = " \t Title \r\n\n  body  \n";

        service.changePageText(before.get(1).id(), text);

        Page expected = new Page(before.get(1).id(), text);
        assertEquals(List.of(before.get(0), expected, before.get(2)), service.pages(work.id()));
        assertEquals(homeBefore, service.pages(home.id()));
        assertEquals(expected, service.page(expected.id()));
    }

    @Test
    void uc5_textCanBecomeEmptyAgain() {
        Section section = service.createSection("Work");
        Page page = service.createPage(section.id());
        service.changePageText(page.id(), "text");

        service.changePageText(page.id(), "");

        assertEquals(List.of(page), service.pages(section.id()));
    }

    @Test
    void uc5_missingTextIsABugInCodeAndChangesNothing() {
        Section section = sectionWithPages("Work", 1);
        List<Page> before = service.pages(section.id());

        var error = assertThrows(IllegalArgumentException.class,
                () -> service.changePageText(before.get(0).id(), null));

        assertEquals("Page text is required", error.getMessage());
        assertEquals(before, service.pages(section.id()));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "unknown"})
    void uc5_unknownPageIsRefusedWithReasonAndChangesNothing(String id) {
        Section section = sectionWithPages("Work", 1);
        List<Page> before = service.pages(section.id());

        assertRefused("There is no page with id " + id, () -> service.page(id));
        assertRefused("There is no page with id " + id, () -> service.changePageText(id, "text"));

        assertEquals(before, service.pages(section.id()));
    }

    @Test
    void uc5_listTitleUpToTheLimitIsNotCut() {
        String longest = "a".repeat(MAX_TITLE_LENGTH);

        assertEquals(longest, service.listTitle(new Page("id-1", "  " + longest + "  \nbody")));
        assertEquals("Untitled", service.listTitle(new Page("id-1", "")));
    }

    @Test
    void uc5_listTitleAboveTheLimitIsCutAndTheTextIsNotChanged() {
        Section section = sectionWithPages("Work", 1);
        String id = service.pages(section.id()).get(0).id();
        String text = "a".repeat(MAX_TITLE_LENGTH) + "b\nbody";
        service.changePageText(id, text);

        String title = service.listTitle(service.page(id));

        assertEquals("a".repeat(MAX_TITLE_LENGTH) + "\u2026", title);
        assertEquals(text, service.page(id).text());
    }

    @Test
    void uc5_emojiCountsAsOneCharacterOfTheListTitle() {
        String longest = "\uD83D\uDCD3".repeat(MAX_TITLE_LENGTH);

        assertEquals(longest, service.listTitle(new Page("id-1", longest)));
        assertEquals(longest + "\u2026", service.listTitle(new Page("id-1", longest + "a")));
    }

    @Test
    void uc9_deletingASectionDeletesItsPagesAndKeepsTheOthers() {
        Section work = sectionWithPages("Work", 2);
        Section home = sectionWithPages("Home", 2);
        List<Page> deleted = service.pages(work.id());
        List<Page> kept = service.pages(home.id());

        service.deleteSection(work.id());

        for (Page page : deleted) {
            assertRefused("There is no page with id " + page.id(), () -> service.page(page.id()));
        }
        assertRefused("There is no section with id " + work.id(), () -> service.pages(work.id()));
        assertEquals(kept, service.pages(home.id()));
    }

    @Test
    void uc3_uc7_renameAndColorChangeOfASectionKeepItsPages() {
        Section section = sectionWithPages("Work", 2);
        List<Page> before = service.pages(section.id());

        service.renameSection(section.id(), "Job");
        service.changeSectionColor(section.id(), NoteColor.SKY);

        assertEquals(before, service.pages(section.id()));
    }

    @Test
    void pageListCannotBeChangedFromOutsideAndIsASnapshot() {
        Section section = sectionWithPages("Work", 1);
        List<Page> before = service.pages(section.id());

        assertThrows(UnsupportedOperationException.class, () -> before.remove(0));
        service.createPage(section.id());

        assertEquals(1, before.size());
        assertEquals(2, service.pages(section.id()).size());
    }

    @Test
    void uc7_newPageIsShownInTheSectionColorAndFollowsIt() {
        Section section = sectionWithPages("Work", 1);
        String id = service.pages(section.id()).get(0).id();
        assertEquals(NoteColor.RED, service.shownPageColor(id));

        service.changeSectionColor(section.id(), NoteColor.SKY);

        assertEquals(NoteColor.SKY, service.shownPageColor(id));
    }

    @ParameterizedTest
    @EnumSource
    void uc7_ownPageColorIsShownAndEverythingElseIsKept(NoteColor color) {
        Section section = sectionWithPages("Work", 3);
        List<Page> before = service.pages(section.id());
        Page page = before.get(1);

        service.changePageColor(page.id(), color);

        assertEquals(color, service.shownPageColor(page.id()));
        assertEquals(NoteColor.RED, service.shownPageColor(before.get(0).id()));
        Page expected = new Page(page.id(), page.text(), color);
        assertEquals(List.of(before.get(0), expected, before.get(2)), service.pages(section.id()));
        assertEquals(List.of(section), service.sections());
    }

    @Test
    void uc7_sectionColorChangeDoesNotAffectAPageWithItsOwnColor() {
        Section section = sectionWithPages("Work", 1);
        String id = service.pages(section.id()).get(0).id();
        service.changePageColor(id, NoteColor.LIME);

        service.changeSectionColor(section.id(), NoteColor.SKY);

        assertEquals(NoteColor.LIME, service.shownPageColor(id));
    }

    @Test
    void uc7_ownColorEqualToTheSectionColorIsStillOwn() {
        Section section = sectionWithPages("Work", 1);
        String id = service.pages(section.id()).get(0).id();
        service.changePageColor(id, NoteColor.RED);

        service.changeSectionColor(section.id(), NoteColor.SKY);

        assertEquals(NoteColor.RED, service.shownPageColor(id));
    }

    @Test
    void uc7_resetPageIsShownInTheSectionColorAgain() {
        Section section = sectionWithPages("Work", 2);
        List<Page> before = service.pages(section.id());
        String id = before.get(0).id();
        service.changePageColor(id, NoteColor.LIME);
        service.changeSectionColor(section.id(), NoteColor.SKY);

        service.resetPageColor(id);

        assertEquals(NoteColor.SKY, service.shownPageColor(id));
        assertEquals(before, service.pages(section.id()));
    }

    @Test
    void uc7_textChangeKeepsThePageColor() {
        Section section = sectionWithPages("Work", 1);
        String id = service.pages(section.id()).get(0).id();
        service.changePageColor(id, NoteColor.LIME);

        service.changePageText(id, "new");

        assertEquals(List.of(new Page(id, "new", NoteColor.LIME)), service.pages(section.id()));
    }

    @Test
    void uc7_missingPageColorIsABugInCodeAndChangesNothing() {
        Section section = sectionWithPages("Work", 1);
        List<Page> before = service.pages(section.id());

        var error = assertThrows(IllegalArgumentException.class,
                () -> service.changePageColor(before.get(0).id(), null));

        assertEquals("Page color is required", error.getMessage());
        assertEquals(before, service.pages(section.id()));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "unknown"})
    void uc7_uc8_unknownPageIsRefusedWithReasonAndChangesNothing(String id) {
        Section section = sectionWithPages("Work", 2);
        List<Page> before = service.pages(section.id());
        String reason = "There is no page with id " + id;

        assertRefused(reason, () -> service.changePageColor(id, NoteColor.LIME));
        assertRefused(reason, () -> service.resetPageColor(id));
        assertRefused(reason, () -> service.shownPageColor(id));
        assertRefused(reason, () -> service.deletePage(id));

        assertEquals(before, service.pages(section.id()));
    }

    @Test
    void uc8_deletedPageDisappearsAndTheOthersAreKept() {
        Section work = sectionWithPages("Work", 3);
        Section home = sectionWithPages("Home", 1);
        List<Page> before = service.pages(work.id());
        List<Page> homeBefore = service.pages(home.id());
        String deleted = before.get(1).id();

        service.deletePage(deleted);

        assertEquals(List.of(before.get(0), before.get(2)), service.pages(work.id()));
        assertEquals(homeBefore, service.pages(home.id()));
        assertRefused("There is no page with id " + deleted, () -> service.page(deleted));
    }

    @Test
    void uc8_deletingTheLastRemainingPageLeavesAnEmptySection() {
        Section section = sectionWithPages("Work", 1);

        service.deletePage(service.pages(section.id()).get(0).id());

        assertEquals(List.of(), service.pages(section.id()));
        assertEquals(List.of(section), service.sections());
    }

    @Test
    void uc8_pageCanBeCreatedAgainAfterADeleteAtTheLimit() {
        Section section = sectionWithPages("Work", MAX_PAGES);
        List<Page> before = service.pages(section.id());
        service.deletePage(before.get(0).id());

        assertTrue(service.canCreatePage(section.id()));
        Page created = service.createPage(section.id());

        assertEquals(List.of(before.get(1), before.get(2), created), service.pages(section.id()));
    }

    @Test
    void uc1_startsEmptyIfNothingWasSaved() {
        assertEquals(List.of(), service.sections());
        assertTrue(service.canCreateSection());
    }

    @Test
    void uc1_startsWithAllSavedDataInTheSameOrderAndSavesNothing() {
        List<SectionWithPages> saved = List.of(
                new SectionWithPages(new Section("s2", "Work", NoteColor.SKY),
                        List.of(new Page("p3", "three", NoteColor.LIME), new Page("p1", ""))),
                new SectionWithPages(new Section("s1", "Home", NoteColor.RED), List.of()));
        repository.saved = saved;

        NoteService restarted = new NoteService(LIMITS, repository);

        assertEquals(saved, contentOf(restarted));
        assertEquals(0, repository.saveCount);
    }

    @Test
    void uc1_dataAboveTheLimitsIsLoadedWholeAndOnlyCreatingIsBlocked() {
        List<Page> pages = new ArrayList<>();
        for (int i = 1; i <= MAX_PAGES + 1; i++) {
            pages.add(new Page("p" + i, "text " + i));
        }
        List<SectionWithPages> saved = new ArrayList<>();
        saved.add(new SectionWithPages(
                new Section("s0", "a".repeat(MAX_NAME_LENGTH + 1), NoteColor.RED), pages));
        for (int i = 1; i <= MAX_SECTIONS; i++) {
            saved.add(new SectionWithPages(new Section("s" + i, "Section " + i, NoteColor.RED), List.of()));
        }
        repository.saved = List.copyOf(saved);

        NoteService restarted = new NoteService(LIMITS, repository);

        assertEquals(saved, contentOf(restarted));
        assertFalse(restarted.canCreateSection());
        assertFalse(restarted.canCreatePage("s0"));
        restarted.changePageText("p1", "new");
        restarted.changeSectionColor("s0", NoteColor.SKY);
        restarted.deletePage("p2");
        assertEquals(List.of(new Page("p1", "new"), pages.get(2), pages.get(3)), restarted.pages("s0"));
    }

    @Test
    void uc1_loadingErrorIsPassedOn() {
        repository.error = new StorageException("broken");

        assertSame(repository.error,
                assertThrows(StorageException.class, () -> new NoteService(LIMITS, repository)));
    }

    @Test
    void uc12_saveWritesAllSectionsAndPagesAsTheyAreNow() {
        Section work = sectionWithPages("Work", 3);
        Section home = service.createSection("Home");
        service.deletePage(service.pages(work.id()).get(0).id());
        service.changePageColor(service.pages(work.id()).get(1).id(), NoteColor.LIME);
        service.renameSection(home.id(), "Family");

        service.save();

        assertEquals(contentOf(service), repository.saved);
        assertEquals(contentOf(service), contentOf(new NoteService(LIMITS, repository)));
    }

    @Test
    void uc12_ifSavingFailsTheDataStaysAndCanBeChangedAndSavedAgain() {
        Section section = sectionWithPages("Work", 2);
        List<SectionWithPages> before = contentOf(service);
        repository.error = new StorageException("disk is full");

        assertSame(repository.error, assertThrows(StorageException.class, service::save));

        assertEquals(before, contentOf(service));
        service.createPage(section.id());
        repository.error = null;
        service.save();
        assertEquals(contentOf(service), repository.saved);
    }

    @Test
    void uc11_nothingIsUnsavedRightAfterTheStart() {
        sectionWithPages("Work", 1);
        service.save();

        assertFalse(new NoteService(LIMITS, new MemoryRepository()).hasUnsavedChanges());
        assertFalse(new NoteService(LIMITS, repository).hasUnsavedChanges());
    }

    @Test
    void uc11_everyChangeMakesTheDataUnsavedAndASaveClearsIt() {
        Section work = sectionWithPages("Work", 2);
        String page = service.pages(work.id()).get(0).id();
        Map<String, Runnable> changes = new LinkedHashMap<>();
        changes.put("create section", () -> service.createSection("Home"));
        changes.put("rename section", () -> service.renameSection(work.id(), "Job"));
        changes.put("section color", () -> service.changeSectionColor(work.id(), NoteColor.SKY));
        changes.put("create page", () -> service.createPage(work.id()));
        changes.put("page text", () -> service.changePageText(page, "new"));
        changes.put("page color", () -> service.changePageColor(page, NoteColor.LIME));
        changes.put("reset page color", () -> service.resetPageColor(page));
        changes.put("delete page", () -> service.deletePage(page));
        changes.put("delete section", () -> service.deleteSection(work.id()));

        changes.forEach((name, change) -> {
            service.save();
            assertFalse(service.hasUnsavedChanges(), "saved before: " + name);
            change.run();
            assertTrue(service.hasUnsavedChanges(), name);
        });
    }

    @Test
    void uc11_refusedOperationsAndBugsInCodeDoNotMakeTheDataUnsaved() {
        Section work = sectionWithPages("Work", MAX_PAGES);
        String page = service.pages(work.id()).get(0).id();
        String tooLong = "a".repeat(MAX_NAME_LENGTH + 1);
        List<Runnable> refused = new ArrayList<>(List.of(
                () -> service.createSection(" "),
                () -> service.createSection(tooLong),
                () -> service.renameSection(work.id(), ""),
                () -> service.renameSection(work.id(), tooLong),
                () -> service.renameSection("unknown", "Home"),
                () -> service.changeSectionColor("unknown", NoteColor.SKY),
                () -> service.changeSectionColor(work.id(), null),
                () -> service.deleteSection("unknown"),
                () -> service.createPage("unknown"),
                () -> service.createPage(work.id()),
                () -> service.changePageText("unknown", "text"),
                () -> service.changePageText(page, null),
                () -> service.changePageColor("unknown", NoteColor.SKY),
                () -> service.changePageColor(page, null),
                () -> service.resetPageColor("unknown"),
                () -> service.deletePage("unknown")));
        while (service.canCreateSection()) {
            service.createSection("Section");
        }
        refused.add(() -> service.createSection("Extra"));
        service.save();

        for (int i = 0; i < refused.size(); i++) {
            Runnable operation = refused.get(i);
            assertThrows(RuntimeException.class, operation::run, "operation " + i);
            assertFalse(service.hasUnsavedChanges(), "operation " + i);
        }
    }

    @Test
    void uc11_afterAFailedSaveTheDataIsStillUnsavedUntilASuccessfulOne() {
        sectionWithPages("Work", 1);
        repository.error = new StorageException("disk is full");

        assertThrows(StorageException.class, service::save);

        assertTrue(service.hasUnsavedChanges());
        repository.error = null;
        service.save();
        assertFalse(service.hasUnsavedChanges());
    }

    private static List<SectionWithPages> contentOf(NoteService service) {
        return service.sections().stream()
                .map(section -> new SectionWithPages(section, service.pages(section.id())))
                .toList();
    }

    private Section sectionWithPages(String name, int count) {
        Section section = service.createSection(name);
        for (int i = 1; i <= count; i++) {
            service.changePageText(service.createPage(section.id()).id(), name + " " + i);
        }
        return section;
    }

    private static void assertRefused(String reason, Runnable operation) {
        var refusal = assertThrows(OperationRefusedException.class, operation::run);
        assertEquals(reason, refusal.getMessage());
    }

    private List<String> sectionNames() {
        return service.sections().stream().map(Section::name).toList();
    }

    /** Keeps the notes in memory. Fails while {@link #error} is set. */
    private static class MemoryRepository implements NoteRepository {

        private List<SectionWithPages> saved = List.of();
        private int saveCount;
        private StorageException error;

        @Override
        public List<SectionWithPages> load() {
            failIfAsked();
            return saved;
        }

        @Override
        public void save(List<SectionWithPages> sections) {
            failIfAsked();
            saved = sections;
            saveCount++;
        }

        private void failIfAsked() {
            if (error != null) {
                throw error;
            }
        }
    }
}
