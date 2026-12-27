package io.github.artsemu.myonenote.desktop.ui;

import static io.github.artsemu.myonenote.desktop.ui.UiParts.wrappedLabel;

import io.github.artsemu.myonenote.core.repository.StorageException;
import io.github.artsemu.myonenote.core.service.NoteService;

import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

/**
 * Saving by the "Save" button, by the interval and on close.
 * The status line shows the time of the last save or the error.
 */
class SaveArea extends VBox {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final NoteService service;
    private final Appearance appearance;
    private final Label status = wrappedLabel("save-status", "");
    private final Timeline autosave;

    /** What had the focus before a click on the button, or null. */
    private Node focusBeforeClick;

    SaveArea(NoteService service, Appearance appearance, Duration autosaveInterval) {
        this.service = service;
        this.appearance = appearance;
        setId("save-area");
        getStyleClass().add("form");

        Button button = new Button("Save");
        button.setId("save-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.addEventFilter(MouseEvent.MOUSE_PRESSED,
                event -> focusBeforeClick = getScene().getFocusOwner());
        button.setOnAction(event -> {
            save();
            returnFocus();
        });

        autosave = new Timeline(new KeyFrame(
                javafx.util.Duration.millis(autosaveInterval.toMillis()), event -> saveChanges()));
        autosave.setCycleCount(Animation.INDEFINITE);

        getChildren().addAll(button, status);
    }

    void startAutosave() {
        autosave.play();
    }

    /**
     * Saves the changes. If it fails, asks whether to close anyway.
     *
     * @return whether the window can be closed
     */
    boolean saveBeforeClosing() {
        // Otherwise autosave could save the notes while the user decides to close without saving.
        autosave.pause();
        boolean canClose = saveChanges() || new ConfirmDialog(getScene().getWindow(), Alert.AlertType.ERROR,
                "close-without-saving", "The notes are not saved. Close anyway?",
                status.getText() + "\n\nIf you close now, the changes since the last save will be lost.",
                "Close without saving", appearance).isConfirmed();
        if (!canClose) {
            autosave.play();
        }
        return canClose;
    }

    /** @return false if there are changes and they could not be saved */
    private boolean saveChanges() {
        return !service.hasUnsavedChanges() || save();
    }

    /** @return whether saving succeeded */
    private boolean save() {
        try {
            service.save();
            status.setText("Saved at " + LocalTime.now().format(TIME));
            status.setTooltip(null);
            return true;
        } catch (StorageException e) {
            status.setText("Not saved. " + e.getMessage());
            // A long path may not fit into the status line.
            status.setTooltip(new Tooltip(status.getText()));
            return false;
        }
    }

    /** After a click the user goes on typing where the cursor was. */
    private void returnFocus() {
        if (focusBeforeClick != null) {
            focusBeforeClick.requestFocus();
            focusBeforeClick = null;
        }
    }
}
