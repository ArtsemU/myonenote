package io.github.artsemu.myonenote.app.config;

import io.github.artsemu.myonenote.core.model.Limits;
import io.github.artsemu.myonenote.core.model.NoteColor;
import io.github.artsemu.myonenote.desktop.ui.Appearance;

import java.nio.file.Path;
import java.time.Duration;
import java.util.EnumMap;
import java.util.Map;

/**
 * Settings of the application as ready values.
 *
 * @param limits limits for {@code core}
 * @param appearance sizes and colors for {@code desktop}
 * @param dataFolder folder of the notes file, may not exist yet
 * @param autosaveInterval how often changed notes are saved automatically
 */
public record AppConfig(Limits limits, Appearance appearance, Path dataFolder, Duration autosaveInterval) {

    /** @throws InvalidConfigException if the file or a value is missing or invalid */
    public static AppConfig read(Path file) {
        PropertiesFile properties = PropertiesFile.read(file);
        Limits limits = new Limits(
                properties.positiveInt("section.max-count"),
                properties.positiveInt("section.name.max-length"),
                properties.positiveInt("page.max-count"),
                properties.positiveInt("page.title.max-length"));
        Map<NoteColor, String> shades = new EnumMap<>(NoteColor.class);
        for (NoteColor color : NoteColor.values()) {
            shades.put(color, properties.shade("color." + color.name()));
        }
        Appearance appearance = new Appearance(
                properties.intNotBelow("window.width", "window.min-width"),
                properties.intNotBelow("window.height", "window.min-height"),
                properties.positiveInt("window.min-width"),
                properties.positiveInt("window.min-height"),
                properties.positiveInt("window.sections.width"),
                properties.positiveInt("window.pages.width"),
                properties.shade("text.color"),
                shades);
        return new AppConfig(limits, appearance, properties.path("data.folder"),
                Duration.ofMinutes(properties.positiveInt("autosave.interval-minutes")));
    }
}
