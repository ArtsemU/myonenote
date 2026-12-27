package io.github.artsemu.myonenote.desktop.ui;

import io.github.artsemu.myonenote.core.service.NoteService;

import java.time.Duration;

import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** The window with three areas: sections, pages and text. Only the text area changes its width with the window. */
class MainWindow {

    private final Appearance appearance;
    private final HBox root;
    private final SaveArea saveArea;

    MainWindow(NoteService service, Appearance appearance, Duration autosaveInterval) {
        this.appearance = appearance;

        PageEditor editor = new PageEditor(service);
        Breadcrumbs breadcrumbs = new Breadcrumbs();
        VBox.setVgrow(editor, Priority.ALWAYS);
        VBox text = new VBox(breadcrumbs, editor);
        // The width depends only on the window, not on the length of the names.
        text.setPrefWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        PagesArea pages = new PagesArea(service, appearance, editor, breadcrumbs);
        fixWidth(pages, appearance.pagesWidth());
        SectionsArea sections = new SectionsArea(service, appearance, pages::show);
        saveArea = new SaveArea(service, appearance, autosaveInterval);
        sections.getChildren().add(saveArea);
        fixWidth(sections, appearance.sectionsWidth());

        root = new HBox(sections, pages, text);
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
        stage.setMinWidth(appearance.minWindowWidth());
        stage.setMinHeight(appearance.minWindowHeight());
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
