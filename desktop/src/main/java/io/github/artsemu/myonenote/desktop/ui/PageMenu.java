package io.github.artsemu.myonenote.desktop.ui;

import io.github.artsemu.myonenote.core.model.NoteColor;

import java.util.function.Consumer;

/** Actions of one page: color, delete. There is no rename, because the title is the first line of the text. */
class PageMenu extends ItemMenu {

    /** @param own the own color of the page, or null if it is shown in the section color */
    PageMenu(NoteColor own, NoteColor sectionColor, Appearance appearance,
             Consumer<NoteColor> onColor, Runnable onResetColor, Runnable onDelete) {
        super("page", appearance);
        addColors(own, onColor).getItems().add(0,
                colorItem("same-as-section", "Same as section", sectionColor, own == null, onResetColor));
        addAction("Delete", onDelete);
    }
}
