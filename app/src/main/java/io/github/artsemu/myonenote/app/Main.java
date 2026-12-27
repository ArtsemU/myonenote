package io.github.artsemu.myonenote.app;

import io.github.artsemu.myonenote.app.config.AppConfig;
import io.github.artsemu.myonenote.app.config.InvalidConfigException;
import io.github.artsemu.myonenote.core.service.NoteService;
import io.github.artsemu.myonenote.desktop.ui.DesktopUi;

import java.nio.file.Path;
import java.time.Clock;

/**
 * Entry point. Does not extend the JavaFX Application class: Java refuses to start such
 * a class when JavaFX is on the class path, as it is when started from an IDE.
 */
public class Main {

    /** Relative to the working directory, which is the project root. */
    private static final Path CONFIG = Path.of("config", "app.properties");

    public static void main(String[] args) {
        AppConfig config;
        try {
            config = AppConfig.read(CONFIG);
        } catch (InvalidConfigException e) {
            DesktopUi.showStartupError(e.getMessage());
            return;
        }
        NoteService service = new NoteService(Clock.systemUTC(), config.limits());
        DesktopUi.openMainWindow(service, config.appearance());
    }
}
