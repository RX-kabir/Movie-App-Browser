package org.example.movieappbrowser;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/org/example/movieappbrowser/fxml/main-view.fxml"));

        Scene scene = new Scene(root, 1200, 800);
        // Start with dark theme
        scene.getStylesheets().add(getClass().getResource("/org/example/movieappbrowser/css/dark-theme.css").toExternalForm());

        stage.setTitle("Movie Scout");
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}