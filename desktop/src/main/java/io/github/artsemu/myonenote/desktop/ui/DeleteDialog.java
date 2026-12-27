package io.github.artsemu.myonenote.desktop.ui;

import javafx.scene.control.Alert;
import javafx.stage.Window;

/** Asks before deleting a section or a page. */
class DeleteDialog extends ConfirmDialog {

    /**
     * @param kind "section" or "page", a part of the question and of the ids
     * @param details what exactly will be deleted
     */
    DeleteDialog(Window owner, String kind, String name, String details, Appearance appearance) {
        super(owner, Alert.AlertType.CONFIRMATION, "delete-" + kind, "Delete " + kind + " \"" + name + "\"?",
                details + " This cannot be undone.", "Delete", appearance);
    }
}
