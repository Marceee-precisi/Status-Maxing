package com.statusmaxing;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Main graphical application for StatusMaxing.
 */
public class App extends Application {

    /**
     * Creates and displays the application window.
     *
     * @param stage primary application stage
     */
    @Override
    public void start(Stage stage) {

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #080b09;");

        Label title = new Label("STATUSMAXING");
        title.setStyle(
                "-fx-text-fill: #55ff85;" +
                "-fx-font-size: 32px;" +
                "-fx-font-family: monospace;" +
                "-fx-font-weight: bold;");

        Label subtitle = new Label("PLAYER STATUS // V1.0");
        subtitle.setStyle(
                "-fx-text-fill: #91a99a;" +
                "-fx-font-family: monospace;");

        VBox header = new VBox(8, title, subtitle);
        header.setAlignment(Pos.CENTER_LEFT);
        root.setTop(header);

        Label status = new Label("SYSTEM ONLINE");
        status.setStyle(
                "-fx-text-fill: #55ff85;" +
                "-fx-font-size: 22px;" +
                "-fx-font-family: monospace;");

        root.setCenter(status);

        Scene scene = new Scene(root, 1100, 800);

        stage.setTitle("StatusMaxing - Life RPG");
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
