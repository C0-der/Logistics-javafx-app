package tsiupackages.logistics;

import javafx.beans.value.ChangeListener;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;

final class ResponsiveLayout {
    private static final double COMPACT_WIDTH = 1100;
    private static final String COMPACT_CLASS = "compact-layout";

    private ResponsiveLayout() {
    }

    static void install(Stage stage) {
        ChangeListener<Number> widthListener = (observable, oldWidth, newWidth) ->
                updateLayout(stage.getScene(), newWidth.doubleValue());

        stage.widthProperty().addListener(widthListener);
        stage.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (oldScene != null) {
                oldScene.widthProperty().removeListener(widthListener);
            }
            if (newScene != null) {
                newScene.widthProperty().addListener(widthListener);
                updateLayout(newScene, newScene.getWidth());
            }
        });

        Scene scene = stage.getScene();
        if (scene != null) {
            scene.widthProperty().addListener(widthListener);
            updateLayout(scene, scene.getWidth());
        }
    }

    private static void updateLayout(Scene scene, double width) {
        if (scene == null || !(scene.getRoot() instanceof Parent)) {
            return;
        }

        Parent root = (Parent) scene.getRoot();
        if (width > 0 && width < COMPACT_WIDTH) {
            if (!root.getStyleClass().contains(COMPACT_CLASS)) {
                root.getStyleClass().add(COMPACT_CLASS);
            }
        } else {
            root.getStyleClass().remove(COMPACT_CLASS);
        }
    }
}
