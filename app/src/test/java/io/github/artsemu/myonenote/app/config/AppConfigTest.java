package io.github.artsemu.myonenote.app.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.artsemu.myonenote.core.model.Limits;
import io.github.artsemu.myonenote.core.model.NoteColor;
import io.github.artsemu.myonenote.desktop.ui.Appearance;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class AppConfigTest {

    /** Tests run in the folder of the app module, the config is in the project root. */
    private static final Path REAL_CONFIG = Path.of("..", "config", "app.properties");

    private static final double MIN_CONTRAST = 4.5;

    @TempDir
    private Path folder;

    private final Map<String, String> values = new LinkedHashMap<>(Map.of(
            "section.max-count", "5",
            "section.name.max-length", "7",
            "color.RED", "#FFFFFF",
            "color.ORANGE", "#abcdef",
            "color.YELLOW", "#000003",
            "color.LIME", "#000004",
            "color.GREEN", "#000005",
            "color.TEAL", "#000006",
            "color.SKY", "#000007",
            "color.BLUE", "#000008"));

    AppConfigTest() {
        values.put("page.max-count", "9");
        values.put("page.title.max-length", "11");
        values.put("data.folder", "my notes/data");
        values.put("autosave.interval-minutes", "13");
        values.put("window.width", "1001");
        values.put("window.height", "702");
        values.put("window.min-width", "805");
        values.put("window.min-height", "606");
        values.put("window.sections.width", "203");
        values.put("window.pages.width", "304");
        values.put("text.color", "#00000B");
        values.put("color.PURPLE", "#000009");
        values.put("color.PINK", "#00000A");
    }

    @Test
    void validFileGivesAllSettings() throws IOException {
        AppConfig config = AppConfig.read(writeConfig());

        assertEquals(new Limits(5, 7, 9, 11), config.limits());
        assertEquals(new Appearance(1001, 702, 805, 606, 203, 304, "#00000B", Map.of(
                NoteColor.RED, "#FFFFFF",
                NoteColor.ORANGE, "#abcdef",
                NoteColor.YELLOW, "#000003",
                NoteColor.LIME, "#000004",
                NoteColor.GREEN, "#000005",
                NoteColor.TEAL, "#000006",
                NoteColor.SKY, "#000007",
                NoteColor.BLUE, "#000008",
                NoteColor.PURPLE, "#000009",
                NoteColor.PINK, "#00000A")), config.appearance());
        assertEquals(Path.of("my notes", "data"), config.dataFolder());
        assertEquals(Duration.ofMinutes(13), config.autosaveInterval());
    }

    @Test
    void missingFileIsAnErrorThatNamesTheFile() {
        Path missing = folder.resolve("absent.properties");

        var error = assertThrows(InvalidConfigException.class, () -> AppConfig.read(missing));

        assertTrue(error.getMessage().contains(missing.toString()), error.getMessage());
    }

    @Test
    void unreadableFileIsAnErrorThatNamesTheFile() throws IOException {
        Path file = Files.writeString(folder.resolve("app.properties"), "color.RED=\\uZZZZ");

        var error = assertThrows(InvalidConfigException.class, () -> AppConfig.read(file));

        assertTrue(error.getMessage().contains(file.toString()), error.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"section.max-count", "section.name.max-length", "page.max-count", "page.title.max-length",
            "data.folder", "autosave.interval-minutes",
            "window.width", "window.height", "window.min-width", "window.min-height",
            "window.sections.width", "window.pages.width", "text.color",
            "color.RED", "color.ORANGE", "color.YELLOW", "color.LIME", "color.GREEN",
            "color.TEAL", "color.SKY", "color.BLUE", "color.PURPLE", "color.PINK"})
    void missingValueIsAnErrorThatNamesTheFileAndTheKey(String key) throws IOException {
        values.remove(key);

        assertErrorNamesFileAndKey(key);
    }

    @ParameterizedTest
    @ValueSource(strings = {"section.max-count", "section.name.max-length", "page.max-count", "page.title.max-length",
            "data.folder", "autosave.interval-minutes",
            "window.width", "window.height", "window.min-width", "window.min-height",
            "window.sections.width", "window.pages.width", "text.color",
            "color.RED", "color.ORANGE", "color.YELLOW", "color.LIME", "color.GREEN",
            "color.TEAL", "color.SKY", "color.BLUE", "color.PURPLE", "color.PINK"})
    void emptyValueIsAnErrorThatNamesTheFileAndTheKey(String key) throws IOException {
        values.put(key, "  ");

        assertErrorNamesFileAndKey(key);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            section.max-count       | 0
            section.max-count       | -1
            section.max-count       | three
            section.max-count       | 2.5
            section.max-count       | 99999999999
            section.name.max-length | 0
            section.name.max-length | -1
            section.name.max-length | twenty
            page.max-count          | 0
            page.title.max-length   | long
            autosave.interval-minutes | 0
            autosave.interval-minutes | -1
            autosave.interval-minutes | 1.5
            autosave.interval-minutes | one
            data.folder             | a\u0000b
            window.width            | 0
            window.height           | -1
            window.min-width        | 0
            window.min-height       | small
            window.sections.width   | wide
            window.pages.width      | 2.5
            text.color              | black
            color.RED               | red
            color.RED               | FFFFFF
            color.RED               | '#FFF'
            color.RED               | '#FFFFFG'
            color.PINK              | '#12345'
            color.PINK              | '#FFFFFF,'
            color.RED               | '#FFFFFF #000000'
            """)
    void invalidValueIsAnErrorThatNamesTheFileAndTheKey(String key, String value) throws IOException {
        values.put(key, value);

        assertErrorNamesFileAndKey(key);
    }

    @Test
    void startingSizeCanBeEqualToTheMinimumSize() throws IOException {
        values.put("window.width", "805");
        values.put("window.height", "606");

        Appearance appearance = AppConfig.read(writeConfig()).appearance();

        assertEquals(805, appearance.windowWidth());
        assertEquals(606, appearance.windowHeight());
    }

    @ParameterizedTest
    @CsvSource({"window.width, 804, window.min-width", "window.height, 605, window.min-height"})
    void startingSizeBelowTheMinimumIsAnErrorThatNamesTheFileAndBothKeys(String key, String value, String minimumKey)
            throws IOException {
        values.put(key, value);

        assertErrorNamesFileAndKey(key);
        assertErrorNamesFileAndKey(minimumKey);
    }

    @Test
    void realConfigIsValid() {
        AppConfig config = AppConfig.read(REAL_CONFIG);

        assertEquals(new Limits(3, 20, 10, 20), config.limits());
        assertEquals(Path.of("data"), config.dataFolder());
        assertEquals(Duration.ofMinutes(1), config.autosaveInterval());
        Appearance appearance = config.appearance();
        assertEquals(new Appearance(1440, 800, 900, 600, 220, 280, "#222222", appearance.shades()), appearance);
        List<String> upperCase = appearance.shades().values().stream().map(String::toUpperCase).toList();
        assertEquals(10, new HashSet<>(upperCase).size(), "colors must be different: " + upperCase);
    }

    @Test
    void textIsReadableOnEveryColorOfTheRealConfig() {
        Appearance appearance = AppConfig.read(REAL_CONFIG).appearance();

        List<String> unreadable = appearance.shades().values().stream()
                .filter(color -> contrast(appearance.textColor(), color) < MIN_CONTRAST)
                .toList();

        assertEquals(List.of(), unreadable,
                "contrast with " + appearance.textColor() + " must be at least " + MIN_CONTRAST);
    }

    /** Contrast ratio by WCAG 2: from 1 for equal colors to 21 for black and white. */
    private static double contrast(String first, String second) {
        double a = luminance(first);
        double b = luminance(second);
        return (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
    }

    private static double luminance(String color) {
        int rgb = Integer.parseInt(color.substring(1), 16);
        return 0.2126 * linear(rgb >> 16) + 0.7152 * linear(rgb >> 8 & 0xFF) + 0.0722 * linear(rgb & 0xFF);
    }

    private static double linear(int channel) {
        double value = channel / 255.0;
        return value <= 0.04045 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
    }

    private void assertErrorNamesFileAndKey(String key) throws IOException {
        Path file = writeConfig();

        var error = assertThrows(InvalidConfigException.class, () -> AppConfig.read(file));

        assertTrue(error.getMessage().contains(file.toString()), error.getMessage());
        assertTrue(error.getMessage().contains("'" + key + "'"), error.getMessage());
    }

    private Path writeConfig() throws IOException {
        String text = values.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining("\n"));
        return Files.writeString(folder.resolve("app.properties"), text);
    }
}
