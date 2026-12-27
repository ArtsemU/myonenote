package io.github.artsemu.myonenote.desktop.ui;

import static io.github.artsemu.myonenote.desktop.ui.UiParts.setShown;
import static io.github.artsemu.myonenote.desktop.ui.UiParts.wrappedLabel;

import io.github.artsemu.myonenote.core.model.Page;
import io.github.artsemu.myonenote.core.model.Section;
import io.github.artsemu.myonenote.core.service.NoteService;

import java.util.List;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** The middle area: the pages of the selected section. Opens the selected page in the editor. */
class PagesArea extends VBox {

    private final NoteService service;
    private final Appearance appearance;
    private final PageEditor editor;

    private final ListView<Page> list = new ListView<>();
    private final Label emptyHint = wrappedLabel("no-pages-hint", "");
    private final Button createButton = new Button("Create page");
    private final Label limitHint = wrappedLabel("page-limit-hint",
            "No more pages can be created in this section: the limit is reached.");

    /** Null if no section is selected. */
    private Section section;
    /** True while the list is redrawn: selection changes are not made by the user then. */
    private boolean redrawing;

    PagesArea(NoteService service, Appearance appearance, PageEditor editor) {
        this.service = service;
        this.appearance = appearance;
        this.editor = editor;

        setId("pages-area");
        getStyleClass().add("area");

        list.setId("page-list");
        list.getStyleClass().add("note-list");
        list.setPlaceholder(emptyHint);
        list.setCellFactory(view -> new PageCell());
        list.getSelectionModel().selectedItemProperty().addListener((property, oldPage, newPage) -> {
            if (!redrawing) {
                editor.show(selectedId());
            }
        });
        VBox.setVgrow(list, Priority.ALWAYS);

        createButton.setId("create-page-button");
        createButton.setMaxWidth(Double.MAX_VALUE);
        createButton.setOnAction(event -> createPage());

        editor.setOnTextChanged(this::refreshTitles);
        getChildren().addAll(list, createButton, limitHint);
        refresh(null);
    }

    /**
     * Shows the pages of a section, or nothing if it is null. Another section opens at its first page.
     * The same section, for example with a new color, keeps the open page.
     */
    void show(Section newSection) {
        boolean same = section != null && newSection != null && section.id().equals(newSection.id());
        section = newSection;
        if (same) {
            refresh(selectedId());
        } else {
            List<Page> pages = pages();
            refresh(pages.isEmpty() ? null : pages.get(0).id());
        }
    }

    private void createPage() {
        Page page = service.createPage(section.id());
        refresh(page.id());
        list.scrollTo(list.getItems().size() - 1);
        editor.focusText();
    }

    /** The list on the screen is always what the service has now. */
    private void refresh(String idToSelect) {
        redrawing = true;
        list.getItems().setAll(pages());
        list.getSelectionModel().clearSelection();
        for (Page page : list.getItems()) {
            if (page.id().equals(idToSelect)) {
                list.getSelectionModel().select(page);
            }
        }
        // Cells of unchanged pages also need the new section color.
        list.refresh();
        redrawing = false;

        boolean canCreate = section != null && service.canCreatePage(section.id());
        createButton.setDisable(!canCreate);
        setShown(limitHint, section != null && !canCreate);
        emptyHint.setText(section == null
                ? "No section selected."
                : "No pages yet. Create the first one.");
        editor.show(selectedId());
    }

    /** Replaces only the changed pages, so the list does not jump while the user is typing. */
    private void refreshTitles() {
        redrawing = true;
        int selected = list.getSelectionModel().getSelectedIndex();
        List<Page> pages = pages();
        for (int i = 0; i < pages.size(); i++) {
            if (!pages.get(i).equals(list.getItems().get(i))) {
                list.getItems().set(i, pages.get(i));
            }
        }
        list.getSelectionModel().select(selected);
        redrawing = false;
    }

    private List<Page> pages() {
        return section == null ? List.of() : service.pages(section.id());
    }

    private String selectedId() {
        Page page = list.getSelectionModel().getSelectedItem();
        return page == null ? null : page.id();
    }

    /** Shows the title of a page on the color of its section. */
    private class PageCell extends ListCell<Page> {

        PageCell() {
            // The cell is as wide as the list, so there is no horizontal scrolling.
            setPrefWidth(0);
        }

        @Override
        protected void updateItem(Page page, boolean empty) {
            super.updateItem(page, empty);
            if (empty || page == null) {
                setText(null);
                setStyle(null);
            } else {
                setText(service.listTitle(page));
                setStyle(appearance.backgroundStyle(section.color()));
            }
        }
    }
}
