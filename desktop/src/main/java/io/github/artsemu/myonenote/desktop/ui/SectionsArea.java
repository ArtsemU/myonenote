package io.github.artsemu.myonenote.desktop.ui;

import io.github.artsemu.myonenote.core.model.Section;
import io.github.artsemu.myonenote.core.service.NoteService;
import io.github.artsemu.myonenote.core.service.OperationRefusedException;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** The left area: the list of sections and creation of a new one. */
class SectionsArea extends VBox {

    private final NoteService service;
    private final Appearance appearance;

    private final ListView<Section> list = new ListView<>();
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

        getChildren().addAll(list, createButton, limitHint, nameForm);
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
        nameField.clear();
        showNameError("");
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
            showNameError(e.getMessage());
            nameField.requestFocus();
            return;
        }
        closeNameForm();
        refresh();
        list.scrollTo(list.getItems().size() - 1);
    }

    private void refresh() {
        list.getItems().setAll(service.sections());
        boolean canCreate = service.canCreateSection();
        createButton.setDisable(!canCreate);
        setShown(limitHint, !canCreate);
    }

    private void showNameError(String reason) {
        nameError.setText(reason);
        setShown(nameError, !reason.isEmpty());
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

    /** Shows the name of a section on its color. */
    private class SectionCell extends ListCell<Section> {

        SectionCell() {
            // The cell is as wide as the list, so there is no horizontal scrolling.
            setPrefWidth(0);
        }

        @Override
        protected void updateItem(Section section, boolean empty) {
            super.updateItem(section, empty);
            if (empty || section == null) {
                setText(null);
                setStyle(null);
            } else {
                setText(section.name());
                setStyle("-fx-background-color: " + appearance.shades().get(section.color()) + ";"
                        + "-fx-text-fill: " + appearance.textColor() + ";");
            }
        }
    }
}
