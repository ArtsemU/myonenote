package io.github.artsemu.myonenote.desktop.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.layout.Region;
import javafx.stage.Window;

/** Asks before deleting a section or a page. Everything except the Delete button means "no". */
class DeleteDialog {

    private static final ButtonType DELETE = new ButtonType("Delete", ButtonBar.ButtonData.OK_DONE);

    private final Alert alert;

    /**
     * @param kind "section" or "page", a part of the question and of the ids
     * @param details what exactly will be deleted
     */
    DeleteDialog(Window owner, String kind, String name, String details, Appearance appearance) {
        alert = new Alert(Alert.AlertType.CONFIRMATION,
                details + " This cannot be undone.", DELETE, ButtonType.CANCEL);
        alert.initOwner(owner);
        alert.setTitle(DesktopUi.TITLE);
        alert.setHeaderText("Delete " + kind + " \"" + name + "\"?");

        DialogPane pane = alert.getDialogPane();
        pane.setId("delete-" + kind + "-dialog");
        pane.getStyleClass().add("delete-dialog");
        pane.setStyle(appearance.textColorStyle());
        pane.setMinHeight(Region.USE_PREF_SIZE);

        Button delete = (Button) pane.lookupButton(DELETE);
        delete.setId("confirm-delete-" + kind + "-button");
        delete.setDefaultButton(false);
        Button cancel = (Button) pane.lookupButton(ButtonType.CANCEL);
        cancel.setId("cancel-delete-" + kind + "-button");
        cancel.setDefaultButton(true);
        alert.setOnShown(event -> cancel.requestFocus());
    }

    boolean isConfirmed() {
        return alert.showAndWait().filter(DELETE::equals).isPresent();
    }
}
