package io.github.artsemu.myonenote.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class SectionTest {

    private static final Instant DATE = Instant.parse("2026-01-02T03:04:05Z");

    @Test
    void validSectionKeepsItsValuesAndTrimsTheName() {
        Section section = new Section("id-1", " \t My work \n", 0, DATE);

        assertEquals("id-1", section.id());
        assertEquals("My work", section.name());
        assertEquals(0, section.color());
        assertEquals(DATE, section.createdAt());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " "})
    void idIsRequired(String id) {
        assertBug("Section id is required", () -> new Section(id, "Work", 0, DATE));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", " \t\n "})
    void nameMustNotBeEmpty(String name) {
        assertRefused("Section name must not be empty", () -> new Section("id-1", name, 0, DATE));
    }

    @Test
    void colorMustNotBeNegative() {
        assertRefused("Section color must not be negative", () -> new Section("id-1", "Work", -1, DATE));
    }

    @Test
    void creationDateIsRequired() {
        assertBug("Section creation date is required", () -> new Section("id-1", "Work", 0, null));
    }

    private static void assertRefused(String reason, Runnable creation) {
        var error = assertThrowsExactly(InvalidSectionException.class, creation::run);
        assertEquals(reason, error.getMessage());
    }

    private static void assertBug(String reason, Runnable creation) {
        var error = assertThrowsExactly(IllegalArgumentException.class, creation::run);
        assertEquals(reason, error.getMessage());
    }
}
