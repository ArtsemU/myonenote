package io.github.artsemu.myonenote.desktop.ui;

import static io.github.artsemu.myonenote.desktop.ui.UiParts.wrappedLabel;

import io.github.artsemu.myonenote.core.service.NoteService;

import java.util.Objects;

import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.StackPane;

/** The right area: the text of the open page. Every change goes to NoteService right away. */
class PageEditor extends StackPane {

    private final NoteService service;
    private final Label noPageHint = wrappedLabel("no-page-hint", "No page is open. Select or create one.");

    private String pageId;
    private Runnable onTextChanged = () -> { };

    PageEditor(NoteService service) {
        this.service = service;
        setId("text-area");
        getStyleClass().add("area");
        getChildren().setAll(noPageHint);
    }

    void setOnTextChanged(Runnable onTextChanged) {
        this.onTextChanged = onTextChanged;
    }

    /**
     * Opens a page, or nothing if the id is null. A page that is already open is not touched,
     * so its cursor, scroll position and undo history stay.
     */
    void show(String newPageId) {
        if (Objects.equals(pageId, newPageId)) {
            return;
        }
        pageId = newPageId;
        getChildren().setAll(newPageId == null ? noPageHint : createField(newPageId));
    }

    void focusText() {
        getChildren().get(0).requestFocus();
    }

    /** Every page gets a new field, so undo cannot bring the text of another page. */
    private TextArea createField(String id) {
        TextArea field = new TextArea(service.page(id).text());
        field.setId("page-text-field");
        field.setWrapText(true);
        field.textProperty().addListener((property, oldText, newText) -> {
            service.changePageText(id, newText);
            onTextChanged.run();
        });
        return field;
    }
}
