package io.github.artsemu.myonenote.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LimitsTest {

    @Test
    void oneIsTheSmallestAllowedValue() {
        Limits limits = new Limits(1, 1, 1, 1);

        assertEquals(1, limits.maxSections());
        assertEquals(1, limits.maxNameLength());
        assertEquals(1, limits.maxPages());
        assertEquals(1, limits.maxTitleLength());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void everyLimitMustBePositive(int value) {
        assertRefused("Maximum number of sections must be positive, but was " + value,
                () -> new Limits(value, 1, 1, 1));
        assertRefused("Maximum name length must be positive, but was " + value,
                () -> new Limits(1, value, 1, 1));
        assertRefused("Maximum number of pages must be positive, but was " + value,
                () -> new Limits(1, 1, value, 1));
        assertRefused("Maximum title length must be positive, but was " + value,
                () -> new Limits(1, 1, 1, value));
    }

    private static void assertRefused(String reason, Runnable creation) {
        var error = assertThrows(IllegalArgumentException.class, creation::run);
        assertEquals(reason, error.getMessage());
    }
}
