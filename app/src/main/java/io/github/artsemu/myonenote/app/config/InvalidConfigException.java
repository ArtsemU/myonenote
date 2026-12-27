package io.github.artsemu.myonenote.app.config;

/** The config cannot be used. The message names the file and, if a value is wrong, its key. */
public class InvalidConfigException extends RuntimeException {

    public InvalidConfigException(String message) {
        super(message);
    }

    public InvalidConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}
