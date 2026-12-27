package io.github.artsemu.myonenote.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class PageTest {

    @Test
    void textIsKeptExactlyAsGiven() {
        String text = " \t Title \r\n\n  body  \n";

        assertEquals(text, new Page("id-1", text).text());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Plan", " \t Plan  ", "Plan\nbody", "Plan\r\nbody", "Plan \n\nbody\n"})
    void uc5_titleIsTheFirstLineTrimmed(String text) {
        assertEquals("Plan", new Page("id-1", text).title());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\n", " \t \nbody", "\r\nbody"})
    void uc5_blankFirstLineGivesUntitled(String text) {
        assertEquals("Untitled", new Page("id-1", text).title());
    }

    @Test
    void uc7_newPageHasNoOwnColor() {
        assertNull(new Page("id-1", "text").color());
    }

    @Test
    void uc7_textChangeKeepsTheColorAndColorChangeKeepsTheText() {
        Page page = new Page("id-1", "text", NoteColor.TEAL);

        assertEquals(new Page("id-1", "new", NoteColor.TEAL), page.withText("new"));
        assertEquals(new Page("id-1", "text", NoteColor.PINK), page.withColor(NoteColor.PINK));
        assertEquals(new Page("id-1", "text"), page.withColor(null));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void idIsRequired(String id) {
        assertBug("Page id is required", () -> new Page(id, "text"));
    }

    @Test
    void textIsRequired() {
        assertBug("Page text is required", () -> new Page("id-1", null));
    }

    private static void assertBug(String reason, Runnable creation) {
        var error = assertThrowsExactly(IllegalArgumentException.class, creation::run);
        assertEquals(reason, error.getMessage());
    }
}
