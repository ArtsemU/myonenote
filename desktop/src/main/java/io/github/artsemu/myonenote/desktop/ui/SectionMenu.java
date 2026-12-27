package io.github.artsemu.myonenote.desktop.ui;

import io.github.artsemu.myonenote.core.model.NoteColor;

import java.util.function.Consumer;

import javafx.scene.control.ContextMenu;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.Region;

/** Actions of one section: rename, color, delete. */
class SectionMenu extends ContextMenu {

    SectionMenu(NoteColor current, Appearance appearance,
                Runnable onRename, Consumer<NoteColor> onColor, Runnable onDelete) {
        setId("section-menu");
        setStyle(appearance.textColorStyle());

        MenuItem rename = new MenuItem("Rename");
        rename.setId("rename-section-item");
        rename.setOnAction(event -> onRename.run());

        Menu colors = new Menu("Color");
        colors.setId("section-color-menu");
        ToggleGroup group = new ToggleGroup();
        for (NoteColor color : NoteColor.values()) {
            RadioMenuItem item = new RadioMenuItem(color.name(), sample(color, appearance));
            item.setId("section-color-" + color.name());
            // A submenu is a window of its own and does not get the style of this menu.
            item.setStyle(appearance.textColorStyle());
            item.setToggleGroup(group);
            item.setSelected(color == current);
            item.setOnAction(event -> onColor.accept(color));
            colors.getItems().add(item);
        }

        MenuItem delete = new MenuItem("Delete");
        delete.setId("delete-section-item");
        delete.setOnAction(event -> onDelete.run());

        getItems().addAll(rename, colors, delete);
    }

    private static Region sample(NoteColor color, Appearance appearance) {
        Region sample = new Region();
        sample.getStyleClass().add("color-sample");
        sample.setStyle(appearance.backgroundStyle(color));
        return sample;
    }
}
