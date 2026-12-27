package io.github.artsemu.myonenote.app;

import io.github.artsemu.myonenote.app.config.AppConfig;
import io.github.artsemu.myonenote.app.config.InvalidConfigException;
import io.github.artsemu.myonenote.core.repository.StorageException;
import io.github.artsemu.myonenote.core.service.NoteService;
import io.github.artsemu.myonenote.desktop.ui.DesktopUi;
import io.github.artsemu.myonenote.storage.file.JsonNoteRepository;

import java.nio.file.Path;

/**
 * Entry point. Does not extend the JavaFX Application class: Java refuses to start such
 * a class when JavaFX is on the class path, as it is when started from an IDE.
 */
public class Main {

    /** Relative to the working directory, which is the project root. */
    private static final Path CONFIG = Path.of("config", "app.properties");
    private static final String NOTES_FILE = "notes.json";

    public static void main(String[] args) {
        AppConfig config;
        try {
            config = AppConfig.read(CONFIG);
        } catch (InvalidConfigException e) {
            DesktopUi.showStartupError(e.getMessage());
            return;
        }
        NoteService service;
        try {
            service = new NoteService(config.limits(), new JsonNoteRepository(config.dataFolder().resolve(NOTES_FILE)));
        } catch (StorageException e) {
            DesktopUi.showStartupError(e.getMessage());
            return;
        }
        DesktopUi.openMainWindow(service, config.appearance());
    }
}
