package io.github.artsemu.myonenote.core.model;

/**
 * Limits that come from config as ready values. All of them are positive.
 *
 * @param maxSections how many sections can exist
 * @param maxNameLength how many characters a section name can have
 * @param paletteSize how many colors the palette has
 */
public record Limits(int maxSections, int maxNameLength, int paletteSize) {

    /** @throws IllegalArgumentException if a limit is not positive, the message says which one */
    public Limits {
        requirePositive(maxSections, "Maximum number of sections");
        requirePositive(maxNameLength, "Maximum name length");
        requirePositive(paletteSize, "Palette size");
    }

    private static void requirePositive(int value, String limit) {
        if (value <= 0) {
            throw new IllegalArgumentException(limit + " must be positive, but was " + value);
        }
    }
}
