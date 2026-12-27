package io.github.artsemu.myonenote.desktop.ui;

import static io.github.artsemu.myonenote.desktop.ui.UiParts.setShown;
import static io.github.artsemu.myonenote.desktop.ui.UiParts.wrappedLabel;

import io.github.artsemu.myonenote.core.repository.StorageException;
import io.github.artsemu.myonenote.core.service.NoteService;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

/** The "Save" button and the status line: the time of the last save or the error. */
class SaveArea extends VBox {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final NoteService service;
    private final Label status = wrappedLabel("save-status", "");

    /** What had the focus before a click on the button, or null. */
    private Node focusBeforeClick;

    SaveArea(NoteService service) {
        this.service = service;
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

        getChildren().addAll(button, status);
        setShown(status, false);
    }

    private void save() {
        try {
            service.save();
            status.setText("Saved at " + LocalTime.now().format(TIME));
        } catch (StorageException e) {
            status.setText("Not saved. " + e.getMessage());
        }
        setShown(status, true);
    }

    /** After a click the user goes on typing where the cursor was. */
    private void returnFocus() {
        if (focusBeforeClick != null) {
            focusBeforeClick.requestFocus();
            focusBeforeClick = null;
        }
    }
}
