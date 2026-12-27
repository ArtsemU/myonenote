package io.github.artsemu.myonenote.desktop.ui;

import javafx.stage.Window;

/** Asks before deleting a section and says how many pages it has. */
class DeleteSectionDialog extends DeleteDialog {

    DeleteSectionDialog(Window owner, String sectionName, int pageCount, Appearance appearance) {
        super(owner, "section", sectionName, pagesText(pageCount), appearance);
    }

    private static String pagesText(int pageCount) {
        return switch (pageCount) {
            case 0 -> "The section has no pages.";
            case 1 -> "The section and its 1 page will be deleted.";
            default -> "The section and its " + pageCount + " pages will be deleted.";
        };
    }
}
