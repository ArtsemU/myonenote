package io.github.artsemu.myonenote.desktop.ui;

import javafx.scene.Node;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;

/** Small helpers shared by the areas of the window. */
final class UiParts {

    private UiParts() {
    }

    /** A hidden node takes no space. */
    static void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }

    static Label wrappedLabel(String id, String text) {
        Label label = new Label(text);
        label.setId(id);
        label.setWrapText(true);
        label.setMinHeight(Region.USE_PREF_SIZE);
        return label;
    }

    /** After a click on the button the focus goes back, so the user can go on typing where the cursor was. */
    static void setOnActionKeepingFocus(ButtonBase button, Runnable action) {
        Node[] focusBeforeClick = new Node[1];
        button.addEventFilter(MouseEvent.MOUSE_PRESSED,
                event -> focusBeforeClick[0] = button.getScene().getFocusOwner());
        button.setOnAction(event -> {
            if (focusBeforeClick[0] != null) {
                focusBeforeClick[0].requestFocus();
                focusBeforeClick[0] = null;
            }
            action.run();
        });
    }
}
