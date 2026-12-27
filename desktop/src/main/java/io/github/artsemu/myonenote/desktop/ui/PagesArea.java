package io.github.artsemu.myonenote.desktop.ui;

import static io.github.artsemu.myonenote.desktop.ui.UiParts.setShown;
import static io.github.artsemu.myonenote.desktop.ui.UiParts.wrappedLabel;

import io.github.artsemu.myonenote.core.model.NoteColor;
import io.github.artsemu.myonenote.core.model.Page;
import io.github.artsemu.myonenote.core.model.Section;
import io.github.artsemu.myonenote.core.service.NoteService;

import java.util.List;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** The middle area: the pages of the selected section. Opens the selected page in the editor and in the breadcrumbs. */
class PagesArea extends VBox {

    private final NoteService service;
    private final Appearance appearance;
    private final PageEditor editor;
    private final Breadcrumbs breadcrumbs;

    private final ListView<Page> list = new ListView<>();
    private final Label emptyHint = wrappedLabel("no-pages-hint", "");
    private final Button createButton = new Button("Create page");
    private final Label limitHint = wrappedLabel("page-limit-hint",
            "No more pages can be created in this section: the limit is reached.");

    /** Null if no section is selected. */
    private Section section;
    /** True while the list is redrawn: selection changes are not made by the user then. */
    private boolean redrawing;

    PagesArea(NoteService service, Appearance appearance, PageEditor editor, Breadcrumbs breadcrumbs) {
        this.service = service;
        this.appearance = appearance;
        this.editor = editor;
        this.breadcrumbs = breadcrumbs;

        setId("pages-area");
        getStyleClass().add("area");

        list.setId("page-list");
        list.getStyleClass().add("note-list");
        list.setPlaceholder(emptyHint);
        list.setCellFactory(view -> new PageCell());
        list.getSelectionModel().selectedItemProperty().addListener((property, oldPage, newPage) -> {
            if (!redrawing) {
                showSelected();
            }
        });
        VBox.setVgrow(list, Priority.ALWAYS);

        createButton.setId("create-page-button");
        createButton.setMaxWidth(Double.MAX_VALUE);
        createButton.setOnAction(event -> createPage());

        editor.setOnTextChanged(this::refreshTitles);
        breadcrumbs.setOnSectionClicked(this::openFirstPage);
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

    /** If the first page is already open, nothing changes. */
    private void openFirstPage() {
        if (!list.getItems().isEmpty() && list.getSelectionModel().getSelectedIndex() != 0) {
            list.getSelectionModel().clearAndSelect(0);
            list.scrollTo(0);
            editor.focusText();
        }
    }

    private void createPage() {
        Page page = service.createPage(section.id());
        refresh(page.id());
        list.scrollTo(list.getItems().size() - 1);
        editor.focusText();
    }

    private PageMenu createPageMenu(Page page) {
        return new PageMenu(page.color(), section.color(), appearance,
                color -> {
                    service.changePageColor(page.id(), color);
                    refreshAndReturnToText(selectedId());
                },
                () -> {
                    service.resetPageColor(page.id());
                    refreshAndReturnToText(selectedId());
                },
                () -> delete(page));
    }

    /** If the open page is deleted, its neighbor opens. Otherwise the open page is not touched. */
    private void delete(Page page) {
        DeleteDialog dialog = new DeleteDialog(getScene().getWindow(), "page", service.listTitle(page),
                "The page and its text will be deleted.", appearance);
        if (dialog.isConfirmed()) {
            int index = list.getItems().indexOf(page);
            String selected = selectedId();
            service.deletePage(page.id());
            refreshAndReturnToText(page.id().equals(selected) ? neighborId(index) : selected);
        }
    }

    /** Returns the page that took the place of the deleted one, or the last one, or null if none are left. */
    private String neighborId(int deletedIndex) {
        List<Page> left = pages();
        return left.isEmpty() ? null : left.get(Math.min(deletedIndex, left.size() - 1)).id();
    }

    /** The "..." button takes the focus, so after an action the cursor goes back to the text. */
    private void refreshAndReturnToText(String idToSelect) {
        refresh(idToSelect);
        if (selectedId() != null) {
            editor.focusText();
        }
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
        // Rows of unchanged pages also need the new section color.
        list.refresh();
        redrawing = false;

        boolean canCreate = section != null && service.canCreatePage(section.id());
        createButton.setDisable(!canCreate);
        setShown(limitHint, section != null && !canCreate);
        emptyHint.setText(section == null
                ? "No section selected."
                : "No pages yet. Create the first one.");
        showSelected();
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
        refreshBreadcrumbs();
    }

    private void showSelected() {
        editor.show(selectedId());
        refreshBreadcrumbs();
    }

    private void refreshBreadcrumbs() {
        Page page = list.getSelectionModel().getSelectedItem();
        breadcrumbs.show(section == null ? null : section.name(), page == null ? null : service.listTitle(page));
    }

    private List<Page> pages() {
        return section == null ? List.of() : service.pages(section.id());
    }

    private String selectedId() {
        Page page = list.getSelectionModel().getSelectedItem();
        return page == null ? null : page.id();
    }

    private class PageCell extends ItemCell<Page> {

        PageCell() {
            super("page", appearance);
        }

        @Override
        String idOf(Page page) {
            return page.id();
        }

        @Override
        String nameOf(Page page) {
            return service.listTitle(page);
        }

        @Override
        NoteColor colorOf(Page page) {
            return service.shownPageColor(page.id());
        }

        @Override
        ItemMenu createMenu(Page page) {
            return createPageMenu(page);
        }
    }
}
