package io.github.artsemu.myonenote.desktop.ui;

import io.github.artsemu.myonenote.core.service.NoteService;

import java.time.Duration;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

/** Starts JavaFX and shows the first window. The application ends when the window is closed. */
public final class DesktopUi {

    static final String TITLE = "MyOneNote";

    private DesktopUi() {
    }

    /** @param autosaveInterval how often changed notes are saved while the window is open */
    public static void openMainWindow(NoteService service, Appearance appearance, Duration autosaveInterval) {
        start(() -> new MainWindow(service, appearance, autosaveInterval).show(new Stage()));
    }

    /** Shows why the application cannot start. */
    public static void showStartupError(String reason) {
        start(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR, reason);
            alert.setTitle(TITLE);
            alert.setHeaderText("The application cannot start");
            alert.getDialogPane().setId("startup-error");
            // Without this a long reason is cut off.
            alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
            alert.show();
        });
    }

    private static void start(Runnable openWindow) {
        Platform.startup(() -> {
            try {
                openWindow.run();
            } catch (RuntimeException e) {
                // Otherwise JavaFX keeps running without a window.
                Platform.exit();
                throw e;
            }
        });
    }
}
