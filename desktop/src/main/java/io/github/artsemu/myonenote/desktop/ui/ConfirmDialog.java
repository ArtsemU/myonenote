package io.github.artsemu.myonenote.desktop.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.layout.Region;
import javafx.stage.Window;

/** Asks before losing data. Everything except the confirming button means "no". */
class ConfirmDialog {

    private final Alert alert;
    private final ButtonType confirm;

    /** @param id the middle part of the ids of the dialog and its buttons */
    ConfirmDialog(Window owner, Alert.AlertType type, String id, String question, String details,
                  String confirmText, Appearance appearance) {
        confirm = new ButtonType(confirmText, ButtonBar.ButtonData.OK_DONE);
        alert = new Alert(type, details, confirm, ButtonType.CANCEL);
        alert.initOwner(owner);
        alert.setTitle(DesktopUi.TITLE);
        alert.setHeaderText(question);

        DialogPane pane = alert.getDialogPane();
        pane.setId(id + "-dialog");
        pane.getStyleClass().add("confirm-dialog");
        pane.setStyle(appearance.textColorStyle());
        pane.setMinHeight(Region.USE_PREF_SIZE);

        Button confirmButton = (Button) pane.lookupButton(confirm);
        confirmButton.setId("confirm-" + id + "-button");
        confirmButton.setDefaultButton(false);
        Button cancel = (Button) pane.lookupButton(ButtonType.CANCEL);
        cancel.setId("cancel-" + id + "-button");
        cancel.setDefaultButton(true);
        alert.setOnShown(event -> cancel.requestFocus());
    }

    final boolean isConfirmed() {
        return alert.showAndWait().filter(confirm::equals).isPresent();
    }
}
