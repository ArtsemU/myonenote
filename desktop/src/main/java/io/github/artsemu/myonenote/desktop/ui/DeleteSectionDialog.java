package io.github.artsemu.myonenote.desktop.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.layout.Region;
import javafx.stage.Window;

/** Asks before deleting a section. Everything except the Delete button means "no". */
class DeleteSectionDialog {

    private static final ButtonType DELETE = new ButtonType("Delete", ButtonBar.ButtonData.OK_DONE);

    private final Alert alert;

    DeleteSectionDialog(Window owner, String sectionName, int pageCount, Appearance appearance) {
        alert = new Alert(Alert.AlertType.CONFIRMATION,
                pagesText(pageCount) + " This cannot be undone.", DELETE, ButtonType.CANCEL);
        alert.initOwner(owner);
        alert.setTitle(DesktopUi.TITLE);
        alert.setHeaderText("Delete section \"" + sectionName + "\"?");

        DialogPane pane = alert.getDialogPane();
        pane.setId("delete-section-dialog");
        pane.setStyle(appearance.textColorStyle());
        pane.setMinHeight(Region.USE_PREF_SIZE);

        Button delete = (Button) pane.lookupButton(DELETE);
        delete.setId("confirm-delete-section-button");
        delete.setDefaultButton(false);
        Button cancel = (Button) pane.lookupButton(ButtonType.CANCEL);
        cancel.setId("cancel-delete-section-button");
        cancel.setDefaultButton(true);
        alert.setOnShown(event -> cancel.requestFocus());
    }

    private static String pagesText(int pageCount) {
        return switch (pageCount) {
            case 0 -> "The section has no pages.";
            case 1 -> "The section and its 1 page will be deleted.";
            default -> "The section and its " + pageCount + " pages will be deleted.";
        };
    }

    boolean isConfirmed() {
        return alert.showAndWait().filter(DELETE::equals).isPresent();
    }
}
