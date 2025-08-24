package org.example.movieappbrowser.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.movieappbrowser.model.Movie;
import org.example.movieappbrowser.util.DatabaseUtil;

import java.sql.SQLException;
import java.util.List;

public class WatchLaterController {
    @FXML
    private ListView<Movie> watchLaterListView;

    @FXML
    public void initialize() {
        // Custom cell factory for beautiful movie items
        watchLaterListView.setCellFactory(param -> new ListCell<Movie>() {
            private final ImageView poster = new ImageView();
            private final Button removeBtn = new Button("Remove");
            private final HBox hbox = new HBox(15);
            private final VBox vbox = new VBox(5);

            {
                // Setup UI components
                poster.setFitWidth(100);
                poster.setPreserveRatio(true);
                poster.setSmooth(true);

                removeBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                removeBtn.setOnAction(event -> {
                    Movie movie = getItem();
                    try {
                        if (DatabaseUtil.removeFromWatchLater(movie.getMovieId())) {
                            watchLaterListView.getItems().remove(movie);
                        }
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                });

                // Layout setup
                hbox.setStyle("-fx-padding: 10; -fx-background-color: #34495e; -fx-background-radius: 5;");
                vbox.setStyle("-fx-padding: 5 0 5 0;");
                HBox.setHgrow(vbox, Priority.ALWAYS);
                hbox.getChildren().addAll(poster, vbox, removeBtn);
            }

            @Override
            protected void updateItem(Movie movie, boolean empty) {
                super.updateItem(movie, empty);
                if (empty || movie == null) {
                    setGraphic(null);
                } else {
                    poster.setImage(movie.getPosterImage());

                    // Clear previous children
                    vbox.getChildren().clear();

                    // Add movie details
                    javafx.scene.control.Label title = new javafx.scene.control.Label(movie.getTitle());
                    title.setFont(Font.font("System", FontWeight.BOLD, 14));

                    javafx.scene.control.Label rating = new javafx.scene.control.Label(
                            String.format("★ %.1f | %d | %s",
                                    movie.getRating(),
                                    movie.getReleaseYear(),
                                    movie.getDuration())
                    );
                    rating.setStyle("-fx-text-fill: #f1c40f;");

                    vbox.getChildren().addAll(title, rating);
                    setGraphic(hbox);
                }
            }
        });

        loadWatchLaterMovies();
    }

    private void loadWatchLaterMovies() {
        try {
            List<Movie> movies = DatabaseUtil.getWatchLaterMovies();
            watchLaterListView.getItems().setAll(movies);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}