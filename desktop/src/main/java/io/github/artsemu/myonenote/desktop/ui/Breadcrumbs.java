package io.github.artsemu.myonenote.desktop.ui;

import static io.github.artsemu.myonenote.desktop.ui.UiParts.setOnActionKeepingFocus;
import static io.github.artsemu.myonenote.desktop.ui.UiParts.setShown;

import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

/** The line above the text: "Section name › Page title". A click on the section opens its first page. */
class Breadcrumbs extends HBox {

    private final Hyperlink section = new Hyperlink();
    private final Label separator = new Label("\u203A");
    private final Label page = new Label();

    Breadcrumbs() {
        setId("breadcrumbs");
        section.setId("breadcrumbs-section");
        page.setId("breadcrumbs-page");
        // Long names are cut, the separator is always whole.
        separator.setMinWidth(Region.USE_PREF_SIZE);
        getChildren().addAll(section, separator, page);
        show(null, null);
    }

    void setOnSectionClicked(Runnable onSectionClicked) {
        setOnActionKeepingFocus(section, onSectionClicked);
    }

    /**
     * @param sectionName null if no section is selected
     * @param pageTitle null if no page is open
     */
    void show(String sectionName, String pageTitle) {
        section.setText(sectionName);
        setShown(section, sectionName != null);
        page.setText(pageTitle);
        setShown(page, pageTitle != null);
        setShown(separator, pageTitle != null);
    }
}
