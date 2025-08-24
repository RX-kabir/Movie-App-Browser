package org.example.movieappbrowser.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.movieappbrowser.model.Movie;
import org.example.movieappbrowser.util.DatabaseUtil;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

public class MainController {
    @FXML private TextField searchField;
    @FXML private ComboBox<String> genreFilter;
    @FXML private ToggleButton themeToggle;
    @FXML private TilePane moviesTilePane;
    @FXML private ImageView currentMoviePoster;
    @FXML private Label currentMovieTitle;
    @FXML private Label currentMovieRating;
    @FXML private Label currentMovieCast;
    @FXML private Label currentMoviePlot;
    @FXML private Label currentMovieGenres;
    @FXML private Button watchLaterButton;
    @FXML private Button viewWatchLaterButton;

    private List<Movie> allMovies;
    private Movie currentlySelectedMovie;
    private boolean isDarkMode = true;

    @FXML
    public void initialize() {
        try {
            watchLaterButton.setVisible(false);
            allMovies = DatabaseUtil.getAllMovies();
            setupGenreFilter();
            refreshMovieGrid(allMovies);
            setupSearchHandler();

            // Initialize theme toggle
            themeToggle.setSelected(true);
            updateTheme();
            themeToggle.setOnAction(e -> toggleTheme());
            themeToggle.setTooltip(new Tooltip("Toggle Light/Dark Mode"));
        } catch (SQLException e) {
            showAlert("Database Error", "Failed to load movies: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSearch() {
        filterMovies();
    }

    @FXML
    private void toggleTheme() {
        isDarkMode = !isDarkMode;
        updateTheme();
    }

    private void updateTheme() {
        Scene scene = themeToggle.getScene();
        if (scene != null) {
            scene.getStylesheets().clear();
            String theme = isDarkMode ? "dark-theme" : "light-theme";
            scene.getStylesheets().add(getClass().getResource(
                    "/org/example/movieappbrowser/css/" + theme + ".css").toExternalForm());

            if (isDarkMode) {
                themeToggle.setText("☀️");
                themeToggle.setStyle("-fx-background-color: #34495e; -fx-text-fill: white;");
            } else {
                themeToggle.setText("🌙");
                themeToggle.setStyle("-fx-background-color: #ecf0f1; -fx-text-fill: black;");
            }
        }
    }

    private void setupGenreFilter() {
        genreFilter.getItems().clear();
        genreFilter.getItems().add("All Genres");
        allMovies.stream()
                .flatMap(movie -> movie.getGenres().stream())
                .distinct()
                .sorted()
                .forEach(genreFilter.getItems()::add);
        genreFilter.getSelectionModel().selectFirst();
    }

    private void setupSearchHandler() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterMovies());
        genreFilter.setOnAction(e -> filterMovies());
    }

    private void filterMovies() {
        String searchTerm = searchField.getText().toLowerCase();
        String selectedGenre = genreFilter.getValue();

        List<Movie> filtered = allMovies.stream()
                .filter(movie ->
                        movie.getTitle().toLowerCase().contains(searchTerm) &&
                                (selectedGenre.equals("All Genres") ||
                                        movie.getGenres().contains(selectedGenre))
                )
                .collect(Collectors.toList());

        refreshMovieGrid(filtered);
    }

    private void refreshMovieGrid(List<Movie> movies) {
        moviesTilePane.getChildren().clear();
        for (Movie movie : movies) {
            moviesTilePane.getChildren().add(createMovieCard(movie));
        }
    }

    private HBox createStarRating(double rating) {
        HBox stars = new HBox(2);
        int fullStars = (int) rating;
        boolean halfStar = (rating - fullStars) >= 0.5;

        for (int i = 0; i < 5; i++) {
            Label star = new Label(i < fullStars ? "★" : "☆");
            star.setStyle((i < fullStars || (i == fullStars && halfStar)) ?
                    "-fx-text-fill: gold; -fx-font-size: 16;" :
                    "-fx-text-fill: #95a5a6; -fx-font-size: 16;");
            stars.getChildren().add(star);
        }

        Label score = new Label(String.format(" %.1f", rating));
        score.setStyle("-fx-text-fill: white;");
        stars.getChildren().add(score);

        return stars;
    }

    private VBox createMovieCard(Movie movie) {
        ImageView poster = new ImageView(movie.getPosterImage());
        poster.setFitWidth(200);
        poster.setPreserveRatio(true);

        Label title = new Label(movie.getTitle());
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: white;");

        HBox stars = createStarRating(movie.getRating());

        Button rateBtn = new Button("Rate");
        rateBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        rateBtn.setOnAction(e -> showRatingDialog(movie));

        VBox card = new VBox(5, poster, title, stars, rateBtn);
        card.setStyle("-fx-padding: 10; -fx-background-color: #34495e; -fx-background-radius: 5;");
        card.setOnMouseClicked(e -> showMovieDetails(movie));

        return card;
    }

    private void showMovieDetails(Movie movie) {
        currentlySelectedMovie = movie;
        currentMoviePoster.setImage(movie.getPosterImage());
        currentMovieTitle.setText(movie.getTitle());
        currentMovieRating.setText(String.format("Rating: %.1f/10", movie.getRating()));
        currentMovieCast.setText("Cast: " + String.join(", ", movie.getCast()));
        currentMoviePlot.setText(movie.getPlot());
        currentMovieGenres.setText("Genres: " + String.join(", ", movie.getGenres()));
        watchLaterButton.setVisible(true);
        updateWatchLaterButton();
    }

    private void updateWatchLaterButton() {
        try {
            if (currentlySelectedMovie != null && DatabaseUtil.isInWatchLater(currentlySelectedMovie.getMovieId())) {
                watchLaterButton.setText("Remove from Watch Later");
                watchLaterButton.setStyle("-fx-background-color: #e74c3c;");
            } else {
                watchLaterButton.setText("Add to Watch Later");
                watchLaterButton.setStyle("-fx-background-color: #3498db;");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleWatchLater() {
        if (currentlySelectedMovie == null) return;

        try {
            boolean success;
            if (DatabaseUtil.isInWatchLater(currentlySelectedMovie.getMovieId())) {
                success = DatabaseUtil.removeFromWatchLater(currentlySelectedMovie.getMovieId());
            } else {
                success = DatabaseUtil.addToWatchLater(currentlySelectedMovie.getMovieId());
            }

            if (success) {
                updateWatchLaterButton();
                showAlert("Success", currentlySelectedMovie.getTitle() +
                        (watchLaterButton.getText().startsWith("Add") ?
                                " added to" : " removed from") + " Watch Later");
            }
        } catch (SQLException e) {
            showAlert("Error", "Database operation failed: " + e.getMessage());
        }
    }

    private void showRatingDialog(Movie movie) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/example/movieappbrowser/fxml/rating-dialog.fxml")
            );
            DialogPane dialogPane = loader.load();

            RatingDialog controller = loader.getController();
            controller.initializeData(
                    movie.getMovieId(),
                    1,
                    movie.getTitle(),
                    () -> refreshMovieGrid(allMovies)
            );

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Rate " + movie.getTitle());
            dialog.showAndWait();
        } catch (IOException e) {
            showAlert("Error", "Failed to load rating dialog: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleViewWatchLater() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/example/movieappbrowser/fxml/watch-later.fxml")
            );
            Scene scene = new Scene(loader.load());

            String theme = isDarkMode ? "dark-theme" : "light-theme";
            scene.getStylesheets().add(getClass().getResource(
                    "/org/example/movieappbrowser/css/" + theme + ".css").toExternalForm());

            Stage stage = new Stage();
            stage.setTitle("Watch Later");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            updateWatchLaterButton();
        } catch (IOException e) {
            showAlert("Error", "Failed to load Watch Later view: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}