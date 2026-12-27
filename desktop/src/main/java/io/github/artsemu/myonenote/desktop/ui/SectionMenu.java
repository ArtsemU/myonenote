package io.github.artsemu.myonenote.desktop.ui;

import io.github.artsemu.myonenote.core.model.NoteColor;

import java.util.function.Consumer;

/** Actions of one section: rename, color, delete. */
class SectionMenu extends ItemMenu {

    SectionMenu(NoteColor current, Appearance appearance,
                Runnable onRename, Consumer<NoteColor> onColor, Runnable onDelete) {
        super("section", appearance);
        addAction("Rename", onRename);
        addColors(current, onColor);
        addAction("Delete", onDelete);
    }
}
