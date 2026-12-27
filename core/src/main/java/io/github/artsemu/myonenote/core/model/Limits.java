package io.github.artsemu.myonenote.core.model;

/**
 * Limits that come from config as ready values. All of them are positive.
 *
 * @param maxSections how many sections can exist
 * @param maxNameLength how many characters a section name can have
 * @param maxPages how many pages one section can have
 * @param maxTitleLength how many characters of a page title the list shows
 */
public record Limits(int maxSections, int maxNameLength, int maxPages, int maxTitleLength) {

    /** @throws IllegalArgumentException if a limit is not positive, the message says which one */
    public Limits {
        requirePositive(maxSections, "Maximum number of sections");
        requirePositive(maxNameLength, "Maximum name length");
        requirePositive(maxPages, "Maximum number of pages");
        requirePositive(maxTitleLength, "Maximum title length");
    }

    private static void requirePositive(int value, String limit) {
        if (value <= 0) {
            throw new IllegalArgumentException(limit + " must be positive, but was " + value);
        }
    }
}
