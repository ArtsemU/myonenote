package io.github.artsemu.myonenote.desktop.ui;

import io.github.artsemu.myonenote.core.model.NoteColor;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Sizes in pixels and colors as #RRGGBB. They come from config as ready values.
 *
 * @param windowWidth starting width, including the frame
 * @param windowHeight starting height, including the frame
 * @param minWindowWidth including the frame
 * @param minWindowHeight including the frame
 * @param sectionsWidth width of the left area
 * @param pagesWidth width of the middle area, the remaining width is text
 * @param textColor color of all texts
 * @param shades a shade for every color name
 */
public record Appearance(int windowWidth, int windowHeight, int minWindowWidth, int minWindowHeight,
                         int sectionsWidth, int pagesWidth,
                         String textColor, Map<NoteColor, String> shades) {

    public Appearance {
        shades = Collections.unmodifiableMap(new EnumMap<>(shades));
    }

    /** Gives the text color to main-window.css. See the text color rule there. */
    String textColorStyle() {
        return "-note-text-color: " + textColor + ";";
    }

    String backgroundStyle(NoteColor color) {
        return "-fx-background-color: " + shades.get(color) + ";";
    }
}
