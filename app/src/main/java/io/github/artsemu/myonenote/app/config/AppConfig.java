package io.github.artsemu.myonenote.app.config;

import io.github.artsemu.myonenote.core.model.Limits;

import java.nio.file.Path;
import java.util.List;

/**
 * Settings of the application as ready values.
 *
 * @param limits limits for {@code core}
 * @param palette colors as #RRGGBB, a color index in {@code core} is a position in this list
 */
public record AppConfig(Limits limits, List<String> palette) {

    public AppConfig {
        palette = List.copyOf(palette);
    }

    /** @throws InvalidConfigException if the file or a value is missing or invalid */
    public static AppConfig read(Path file) {
        PropertiesFile properties = PropertiesFile.read(file);
        List<String> palette = properties.colors("palette");
        Limits limits = new Limits(
                properties.positiveInt("section.max-count"),
                properties.positiveInt("section.name.max-length"),
                palette.size());
        return new AppConfig(limits, palette);
    }
}
