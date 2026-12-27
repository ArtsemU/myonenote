package io.github.artsemu.myonenote.app;

import io.github.artsemu.myonenote.app.config.AppConfig;
import io.github.artsemu.myonenote.app.config.InvalidConfigException;
import io.github.artsemu.myonenote.core.repository.StorageException;
import io.github.artsemu.myonenote.core.service.NoteService;
import io.github.artsemu.myonenote.desktop.ui.DesktopUi;
import io.github.artsemu.myonenote.storage.file.DataFolderLock;
import io.github.artsemu.myonenote.storage.file.JsonNoteRepository;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Entry point. Does not extend the JavaFX Application class: Java refuses to start such
 * a class when JavaFX is on the class path, as it is when started from an IDE.
 */
public class Main {

    /** Relative to the working directory, which is the project root. */
    private static final Path CONFIG = Path.of("config", "app.properties");
    private static final String NOTES_FILE = "notes.json";

    /**
     * Held until the process ends, so also during the last save. Never read, but needed:
     * without a reference Java would close the lock file and free the lock.
     */
    private static DataFolderLock lock;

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
            // Before loading: a second copy must not even read the notes.
            Optional<DataFolderLock> taken = DataFolderLock.tryTake(config.dataFolder());
            if (taken.isEmpty()) {
                DesktopUi.showStartupError("MyOneNote is already running");
                return;
            }
            lock = taken.get();
            service = new NoteService(config.limits(), new JsonNoteRepository(config.dataFolder().resolve(NOTES_FILE)));
        } catch (StorageException e) {
            DesktopUi.showStartupError(e.getMessage());
            return;
        }
        DesktopUi.openMainWindow(service, config.appearance(), config.autosaveInterval());
    }
}
