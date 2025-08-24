package org.example.movieappbrowser.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.movieappbrowser.model.Movie;
import org.example.movieappbrowser.util.DatabaseUtil;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class MovieDetailController {
    @FXML private Label titleLabel;
    @FXML private Label ratingLabel;
    @FXML private Label genresLabel;
    @FXML private Label castLabel;
    @FXML private Label plotLabel;
    @FXML private ImageView posterImage;
    @FXML private VBox reviewsContainer;
    @FXML private Button rateButton;

    private Movie movie;
    private final int currentUserId = 1; // Hardcoded for now

    public void initializeMovie(Movie movie) {
        this.movie = movie;
        titleLabel.setText(movie.getTitle());
        ratingLabel.setText(String.format("★ %.1f/10", movie.getRating()));
        genresLabel.setText("Genres: " + String.join(", ", movie.getGenres()));
        castLabel.setText("Cast: " + String.join(", ", movie.getCast()));
        plotLabel.setText(movie.getPlot());
        posterImage.setImage(movie.getPosterImage());

        loadReviews();
    }

    private void loadReviews() {
        reviewsContainer.getChildren().clear();

        try {
            List<Map<String, Object>> reviews = DatabaseUtil.getMovieRatings(movie.getMovieId());

            if (reviews.isEmpty()) {
                Label noReviews = new Label("No reviews yet");
                noReviews.setStyle("-fx-font-style: italic; -fx-text-fill: #95a5a6;");
                reviewsContainer.getChildren().add(noReviews);
                return;
            }

            for (Map<String, Object> review : reviews) {
                VBox reviewBox = new VBox(5);
                reviewBox.setStyle("-fx-padding: 10; -fx-background-color: #34495e; -fx-background-radius: 5;");

                HBox header = new HBox(10);
                Label userLabel = new Label(review.get("username").toString());
                userLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: white;");

                Label ratingLabel = new Label(String.format("★ %.1f", review.get("rating")));
                ratingLabel.setStyle("-fx-text-fill: #f1c40f;");

                Label dateLabel = new Label(review.get("date").toString());
                dateLabel.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 11;");

                header.getChildren().addAll(userLabel, ratingLabel, dateLabel);

                if (review.get("review") != null) {
                    TextArea reviewText = new TextArea(review.get("review").toString());
                    reviewText.setEditable(false);
                    reviewText.setWrapText(true);
                    reviewText.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-border-color: transparent;");
                    reviewBox.getChildren().addAll(header, reviewText);
                } else {
                    reviewBox.getChildren().add(header);
                }

                reviewsContainer.getChildren().add(reviewBox);
            }
        } catch (SQLException e) {
            showError("Failed to load reviews", e.getMessage());
        }
    }

    @FXML
    private void handleRateMovie() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/movieappbrowser/fxml/rating-dialog.fxml"));
            DialogPane dialogPane = loader.load();

            RatingDialog controller = loader.getController();
            controller.initializeData(
                    movie.getMovieId(),
                    currentUserId,
                    movie.getTitle(),
                    this::loadReviews
            );

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Rate " + movie.getTitle());
            dialog.showAndWait();

        } catch (IOException e) {
            showError("Failed to load rating dialog", e.getMessage());
        }
    }

    private void showError(String title, String message) {
        new Alert(Alert.AlertType.ERROR, message, ButtonType.OK).show();
    }
}