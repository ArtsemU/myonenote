package io.github.artsemu.myonenote.app.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Properties;
import java.util.regex.Pattern;

/** A properties file where every requested value is required and checked. No default values. */
class PropertiesFile {

    private static final Pattern SHADE = Pattern.compile("#[0-9A-Fa-f]{6}");

    private final Path file;
    private final Properties properties;

    private PropertiesFile(Path file, Properties properties) {
        this.file = file;
        this.properties = properties;
    }

    static PropertiesFile read(Path file) {
        if (!Files.isRegularFile(file)) {
            throw new InvalidConfigException("Config file not found: " + file);
        }
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            properties.load(reader);
        } catch (IOException | IllegalArgumentException e) {
            throw new InvalidConfigException("Config file cannot be read: " + file, e);
        }
        return new PropertiesFile(file, properties);
    }

    int positiveInt(String key) {
        String value = required(key);
        try {
            int number = Integer.parseInt(value);
            if (number > 0) {
                return number;
            }
        } catch (NumberFormatException e) {
            // Refused below together with zero and negative numbers.
        }
        throw invalid(key, value, "a whole number, 1 or more");
    }

    /** Reads a positive number that must not be smaller than the value of another key. */
    int intNotBelow(String key, String minimumKey) {
        int minimum = positiveInt(minimumKey);
        int number = positiveInt(key);
        if (number < minimum) {
            throw invalid(key, String.valueOf(number), "at least " + minimum + ", the value of '" + minimumKey + "'");
        }
        return number;
    }

    /** Reads one color as #RRGGBB. */
    String shade(String key) {
        String value = required(key);
        if (!SHADE.matcher(value).matches()) {
            throw invalid(key, value, "a color as #RRGGBB");
        }
        return value;
    }

    Path path(String key) {
        String value = required(key);
        try {
            return Path.of(value);
        } catch (InvalidPathException e) {
            throw invalid(key, value, "a path");
        }
    }

    private String required(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new InvalidConfigException("Config file " + file + ": value of '" + key + "' is missing");
        }
        return value.strip();
    }

    private InvalidConfigException invalid(String key, String value, String expected) {
        return new InvalidConfigException("Config file " + file + ": invalid value '" + value
                + "' of '" + key + "', expected " + expected);
    }
}
