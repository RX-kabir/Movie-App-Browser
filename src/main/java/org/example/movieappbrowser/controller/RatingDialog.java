package org.example.movieappbrowser.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;
import org.example.movieappbrowser.util.DatabaseUtil;
import java.sql.SQLException;

public class RatingDialog {
    @FXML private Slider ratingSlider;
    @FXML private TextArea reviewText;
    @FXML private Label movieTitle;
    @FXML private Label currentRatingLabel;
    @FXML private Label ratingValueLabel;

    private int movieId;
    private int userId;
    private Runnable refreshCallback;

    @FXML
    public void initialize() {
        // Setup slider listener
        ratingSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            ratingValueLabel.setText(String.format("%.1f ★", newVal.doubleValue()));
        });
    }

    public void initializeData(int movieId, int userId, String title, Runnable callback) {
        this.movieId = movieId;
        this.userId = userId;
        this.refreshCallback = callback;
        movieTitle.setText(title);

        try {
            Double userRating = DatabaseUtil.getUserRating(movieId, userId);
            if (userRating != null) {
                ratingSlider.setValue(userRating);
                currentRatingLabel.setText(String.format("Your Rating: %.1f ★", userRating));
            }
        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Failed to load rating", e.getMessage());
        }
    }

    @FXML
    private void handleSubmit() {
        try {
            boolean success = DatabaseUtil.submitRating(
                    movieId,
                    userId,
                    ratingSlider.getValue(),
                    reviewText.getText()
            );

            if (success) {
                closeDialog();
                if (refreshCallback != null) refreshCallback.run();
            }
        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Failed to submit rating", e.getMessage());
        }
    }

    @FXML
    private void closeDialog() {
        ((Stage) ratingSlider.getScene().getWindow()).close();
    }

    private void showAlert(AlertType type, String title, String message) {
        new Alert(type, message, ButtonType.OK).showAndWait();
    }
}