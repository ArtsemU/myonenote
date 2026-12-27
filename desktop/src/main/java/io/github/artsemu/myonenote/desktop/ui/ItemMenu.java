package io.github.artsemu.myonenote.desktop.ui;

import io.github.artsemu.myonenote.core.model.NoteColor;

import java.util.Locale;
import java.util.function.Consumer;

import javafx.scene.control.ContextMenu;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.Region;

/** The common part of the section menu and the page menu. The ids contain the kind of the item. */
abstract class ItemMenu extends ContextMenu {

    private final String kind;
    private final Appearance appearance;
    private final ToggleGroup colorGroup = new ToggleGroup();

    /** @param kind "section" or "page" */
    ItemMenu(String kind, Appearance appearance) {
        this.kind = kind;
        this.appearance = appearance;
        setId(kind + "-menu");
    }

    final void addAction(String name, Runnable action) {
        MenuItem item = new MenuItem(name);
        item.setId(name.toLowerCase(Locale.ROOT) + "-" + kind + "-item");
        item.setOnAction(event -> action.run());
        styleText(item);
        getItems().add(item);
    }

    /**
     * Adds a submenu with all colors.
     *
     * @param current the color to mark, or null to mark none
     */
    final Menu addColors(NoteColor current, Consumer<NoteColor> onColor) {
        Menu colors = new Menu("Color");
        colors.setId(kind + "-color-menu");
        styleText(colors);
        for (NoteColor color : NoteColor.values()) {
            colors.getItems().add(
                    colorItem(color.name(), color.name(), color, color == current, () -> onColor.accept(color)));
        }
        getItems().add(colors);
        return colors;
    }

    final RadioMenuItem colorItem(String idEnd, String text, NoteColor sample, boolean marked, Runnable action) {
        RadioMenuItem item = new RadioMenuItem(text, sample(sample));
        item.setId(kind + "-color-" + idEnd);
        item.setToggleGroup(colorGroup);
        item.setSelected(marked);
        item.setOnAction(event -> action.run());
        styleText(item);
        return item;
    }

    /** Styles each item: a submenu is a window of its own and does not get the style of the menu. */
    private void styleText(MenuItem item) {
        item.getStyleClass().add("note-menu-item");
        item.setStyle(appearance.textColorStyle());
    }

    private Region sample(NoteColor color) {
        Region sample = new Region();
        sample.getStyleClass().add("color-sample");
        sample.setStyle(appearance.backgroundStyle(color));
        return sample;
    }
}
