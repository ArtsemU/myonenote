package io.github.artsemu.myonenote.desktop.ui;

import io.github.artsemu.myonenote.core.service.NoteService;

import java.time.Duration;

import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

/** The window of a fixed size with three areas: sections, pages and text. */
class MainWindow {

    private final Appearance appearance;
    private final HBox root;
    private final SaveArea saveArea;

    MainWindow(NoteService service, Appearance appearance, Duration autosaveInterval) {
        this.appearance = appearance;

        PageEditor editor = new PageEditor(service);
        HBox.setHgrow(editor, Priority.ALWAYS);
        PagesArea pages = new PagesArea(service, appearance, editor);
        fixWidth(pages, appearance.pagesWidth());
        SectionsArea sections = new SectionsArea(service, appearance, pages::show);
        saveArea = new SaveArea(service, appearance, autosaveInterval);
        sections.getChildren().add(saveArea);
        fixWidth(sections, appearance.sectionsWidth());

        root = new HBox(sections, pages, editor);
        root.setId("main-window");
        root.setStyle(appearance.textColorStyle());
    }

    void show(Stage stage) {
        Scene scene = new Scene(root);
        scene.getStylesheets().add(MainWindow.class.getResource("main-window.css").toExternalForm());
        stage.setTitle(DesktopUi.TITLE);
        stage.setScene(scene);
        stage.setWidth(appearance.windowWidth());
        stage.setHeight(appearance.windowHeight());
        stage.setResizable(false);
        stage.setOnCloseRequest(event -> {
            if (!saveArea.saveBeforeClosing()) {
                event.consume();
            }
        });
        stage.show();
        saveArea.startAutosave();
    }

    private static void fixWidth(Region area, double width) {
        area.setMinWidth(width);
        area.setPrefWidth(width);
        area.setMaxWidth(width);
    }
}
