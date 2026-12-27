package io.github.artsemu.myonenote.desktop.ui;

import io.github.artsemu.myonenote.core.service.NoteService;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** The window of a fixed size with three areas: sections, pages and text. */
class MainWindow {

    private final Appearance appearance;
    private final HBox root;

    MainWindow(NoteService service, Appearance appearance) {
        this.appearance = appearance;

        Region sections = new SectionsArea(service, appearance);
        fixWidth(sections, appearance.sectionsWidth());
        Region pages = placeholder("pages-area", "Pages will be here");
        fixWidth(pages, appearance.pagesWidth());
        Region text = placeholder("text-area", "Text will be here");
        HBox.setHgrow(text, Priority.ALWAYS);

        root = new HBox(sections, pages, text);
        root.setId("main-window");
        root.setStyle("-note-text-color: " + appearance.textColor() + ";");
    }

    void show(Stage stage) {
        Scene scene = new Scene(root);
        scene.getStylesheets().add(MainWindow.class.getResource("main-window.css").toExternalForm());
        stage.setTitle(DesktopUi.TITLE);
        stage.setScene(scene);
        stage.setWidth(appearance.windowWidth());
        stage.setHeight(appearance.windowHeight());
        stage.setResizable(false);
        stage.show();
    }

    private static Region placeholder(String id, String text) {
        StackPane area = new StackPane(new Label(text));
        area.setId(id);
        area.getStyleClass().add("area");
        return area;
    }

    private static void fixWidth(Region area, double width) {
        area.setMinWidth(width);
        area.setPrefWidth(width);
        area.setMaxWidth(width);
    }
}
