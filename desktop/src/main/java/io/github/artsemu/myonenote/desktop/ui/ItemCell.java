package io.github.artsemu.myonenote.desktop.ui;

import io.github.artsemu.myonenote.core.model.NoteColor;

import javafx.geometry.Side;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * A row of the section list or the page list: a name on a color and the "..." button.
 * The button and a right click open the same menu.
 */
abstract class ItemCell<T> extends ListCell<T> {

    private final String kind;
    private final Appearance appearance;
    private final Label name = new Label();
    private final Button menuButton = new Button("...");
    private final HBox row = new HBox(name, menuButton);

    /** @param kind "section" or "page", the start of the button id */
    ItemCell(String kind, Appearance appearance) {
        this.kind = kind;
        this.appearance = appearance;
        // The cell is as wide as the list, so there is no horizontal scrolling.
        setPrefWidth(0);

        name.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(name, Priority.ALWAYS);
        menuButton.setMinWidth(Region.USE_PREF_SIZE);
        menuButton.setOnAction(event -> createMenu(getItem()).show(menuButton, Side.BOTTOM, 0, 0));
        row.getStyleClass().add("item-row");

        // Otherwise a right click also selects the row, and another page or section opens.
        addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (event.getButton() == MouseButton.SECONDARY && !isEditing()) {
                event.consume();
            }
        });
        setOnContextMenuRequested(event -> {
            if (!isEmpty() && !isEditing()) {
                createMenu(getItem()).show(this, event.getScreenX(), event.getScreenY());
            }
        });
    }

    abstract String idOf(T item);

    abstract String nameOf(T item);

    abstract NoteColor colorOf(T item);

    abstract ItemMenu createMenu(T item);

    final void showRow() {
        setGraphic(row);
    }

    @Override
    protected void updateItem(T item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || item == null) {
            setGraphic(null);
            setStyle(null);
            return;
        }
        name.setText(nameOf(item));
        menuButton.setId(kind + "-menu-button-" + idOf(item));
        setStyle(appearance.backgroundStyle(colorOf(item)));
        if (!isEditing()) {
            showRow();
        }
    }
}
