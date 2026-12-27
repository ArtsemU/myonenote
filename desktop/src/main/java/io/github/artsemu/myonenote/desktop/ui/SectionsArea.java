package io.github.artsemu.myonenote.desktop.ui;

import io.github.artsemu.myonenote.core.model.NoteColor;
import io.github.artsemu.myonenote.core.model.Section;
import io.github.artsemu.myonenote.core.service.NoteService;
import io.github.artsemu.myonenote.core.service.OperationRefusedException;

import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** The left area: the list of sections, their actions and creation of a new one. */
class SectionsArea extends VBox {

    private final NoteService service;
    private final Appearance appearance;

    private final ListView<Section> list = new ListView<>();
    private final Label renameError = wrappedLabel("section-rename-error", "");
    private final Button createButton = new Button("Create section");
    private final Label limitHint = wrappedLabel("section-limit-hint",
            "No more sections can be created: the limit is reached.");

    private final TextField nameField = new TextField();
    private final Label nameError = wrappedLabel("section-name-error", "");
    private final VBox nameForm = createNameForm();

    SectionsArea(NoteService service, Appearance appearance) {
        this.service = service;
        this.appearance = appearance;

        setId("sections-area");
        getStyleClass().add("area");

        list.setId("section-list");
        list.setPlaceholder(wrappedLabel("no-sections-hint", "No sections yet. Create the first one."));
        list.setCellFactory(view -> new SectionCell());
        VBox.setVgrow(list, Priority.ALWAYS);

        createButton.setId("create-section-button");
        createButton.setMaxWidth(Double.MAX_VALUE);
        createButton.setOnAction(event -> openNameForm());

        getChildren().addAll(list, renameError, createButton, limitHint, nameForm);
        showError(renameError, "");
        closeNameForm();
        refresh();
    }

    private VBox createNameForm() {
        nameField.setId("section-name-field");
        nameField.setPromptText("Section name");

        Button confirm = new Button("Create");
        confirm.setId("confirm-section-button");
        confirm.setDefaultButton(true);
        confirm.setOnAction(event -> createSection());

        Button cancel = new Button("Cancel");
        cancel.setId("cancel-section-button");
        cancel.setCancelButton(true);
        cancel.setOnAction(event -> closeNameForm());

        HBox buttons = new HBox(confirm, cancel);
        buttons.getStyleClass().add("buttons");
        VBox form = new VBox(nameField, nameError, buttons);
        form.setId("section-name-form");
        form.getStyleClass().add("form");
        return form;
    }

    private void openNameForm() {
        cancelRename();
        nameField.clear();
        showError(nameError, "");
        setShown(createButton, false);
        setShown(nameForm, true);
        nameField.requestFocus();
    }

    private void closeNameForm() {
        setShown(nameForm, false);
        setShown(createButton, true);
    }

    /** On a refusal the form stays open with the typed text. */
    private void createSection() {
        try {
            service.createSection(nameField.getText());
        } catch (OperationRefusedException e) {
            showError(nameError, e.getMessage());
            nameField.requestFocus();
            return;
        }
        closeNameForm();
        refresh();
        list.scrollTo(list.getItems().size() - 1);
    }

    /** The name turns into a field in the list, see {@link SectionCell#startEdit()}. */
    private void startRename(Section section) {
        closeNameForm();
        edit(list.getItems().indexOf(section));
    }

    private void cancelRename() {
        edit(-1);
    }

    /** The list is editable only for this call: otherwise a double click or F2 would start a rename too. */
    private void edit(int index) {
        list.setEditable(true);
        list.edit(index);
        list.setEditable(false);
    }

    /** On a refusal the field stays open with the typed text. */
    private void rename(Section section, String newName) {
        try {
            service.renameSection(section.id(), newName);
        } catch (OperationRefusedException e) {
            showError(renameError, e.getMessage());
            return;
        }
        cancelRename();
        refresh();
        list.requestFocus();
    }

    private void changeColor(Section section, NoteColor color) {
        service.changeSectionColor(section.id(), color);
        refresh();
    }

    private void delete(Section section) {
        if (new DeleteSectionDialog(getScene().getWindow(), section.name(), appearance).isConfirmed()) {
            service.deleteSection(section.id());
            refresh();
        }
    }

    private SectionMenu createMenu(Section section) {
        cancelRename();
        return new SectionMenu(section.color(), appearance,
                () -> startRename(section),
                color -> changeColor(section, color),
                () -> delete(section));
    }

    /** The list on the screen is always what the service has now. */
    private void refresh() {
        list.getItems().setAll(service.sections());
        boolean canCreate = service.canCreateSection();
        createButton.setDisable(!canCreate);
        setShown(limitHint, !canCreate);
    }

    /** An empty reason hides the label. */
    private static void showError(Label label, String reason) {
        label.setText(reason);
        setShown(label, !reason.isEmpty());
    }

    /** A hidden node takes no space. */
    private static void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }

    private static Label wrappedLabel(String id, String text) {
        Label label = new Label(text);
        label.setId(id);
        label.setWrapText(true);
        label.setMinHeight(Region.USE_PREF_SIZE);
        return label;
    }

    /** Shows the name of a section on its color and the "..." button. While renaming, a field instead. */
    private class SectionCell extends ListCell<Section> {

        private final Label name = new Label();
        private final Button menuButton = new Button("...");
        private final HBox row = new HBox(name, menuButton);
        private final TextField field = new TextField();

        SectionCell() {
            // The cell is as wide as the list, so there is no horizontal scrolling.
            setPrefWidth(0);

            name.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(name, Priority.ALWAYS);
            menuButton.setMinWidth(Region.USE_PREF_SIZE);
            menuButton.setOnAction(event -> createMenu(getItem()).show(menuButton, Side.BOTTOM, 0, 0));
            row.getStyleClass().add("section-row");

            field.setId("section-rename-field");
            field.addEventFilter(KeyEvent.KEY_PRESSED, this::onFieldKey);
            setOnContextMenuRequested(event -> {
                if (!isEmpty() && !isEditing()) {
                    createMenu(getItem()).show(this, event.getScreenX(), event.getScreenY());
                }
            });
        }

        private void onFieldKey(KeyEvent event) {
            if (event.getCode() == KeyCode.ENTER) {
                event.consume();
                rename(getItem(), field.getText());
            } else if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                cancelRename();
                list.requestFocus();
            }
        }

        @Override
        public void startEdit() {
            super.startEdit();
            if (isEditing()) {
                field.setText(getItem().name());
                setGraphic(field);
                field.requestFocus();
                field.selectAll();
            }
        }

        @Override
        public void cancelEdit() {
            super.cancelEdit();
            showError(renameError, "");
            setGraphic(row);
        }

        @Override
        protected void updateItem(Section section, boolean empty) {
            super.updateItem(section, empty);
            if (empty || section == null) {
                setGraphic(null);
                setStyle(null);
                return;
            }
            name.setText(section.name());
            menuButton.setId("section-menu-button-" + section.id());
            setStyle(appearance.backgroundStyle(section.color()));
            if (!isEditing()) {
                setGraphic(row);
            }
        }
    }
}
