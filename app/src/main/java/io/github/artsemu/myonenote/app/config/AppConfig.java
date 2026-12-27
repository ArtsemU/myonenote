package io.github.artsemu.myonenote.app.config;

import io.github.artsemu.myonenote.core.model.Limits;
import io.github.artsemu.myonenote.core.model.NoteColor;

import java.nio.file.Path;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Settings of the application as ready values.
 *
 * @param limits limits for {@code core}
 * @param shades a shade as #RRGGBB for every color name
 */
public record AppConfig(Limits limits, Map<NoteColor, String> shades) {

    public AppConfig {
        shades = Collections.unmodifiableMap(new EnumMap<>(shades));
    }

    /** @throws InvalidConfigException if the file or a value is missing or invalid */
    public static AppConfig read(Path file) {
        PropertiesFile properties = PropertiesFile.read(file);
        Limits limits = new Limits(
                properties.positiveInt("section.max-count"),
                properties.positiveInt("section.name.max-length"));
        Map<NoteColor, String> shades = new EnumMap<>(NoteColor.class);
        for (NoteColor color : NoteColor.values()) {
            shades.put(color, properties.shade("color." + color.name()));
        }
        return new AppConfig(limits, shades);
    }
}
