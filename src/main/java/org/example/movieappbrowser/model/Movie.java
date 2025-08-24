package org.example.movieappbrowser.model;

import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

import java.io.InputStream;
import java.util.List;

public class Movie {
    private final int movieId;
    private final String title;
    private final List<String> cast;
    private final String duration;
    private final double rating;
    private final String plot;
    private final String posterPath;
    private final int releaseYear;
    private final List<String> genres;

    public Movie(int movieId, String title, List<String> cast, String duration,
                 double rating, String plot, String posterPath, int releaseYear,
                 List<String> genres) {
        this.movieId = movieId;
        this.title = title;
        this.cast = cast;
        this.duration = duration;
        this.rating = rating;
        this.plot = plot;
        this.posterPath = posterPath;
        this.releaseYear = releaseYear;
        this.genres = genres;
    }

    // Getters
    public int getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public List<String> getCast() { return cast; }
    public String getDuration() { return duration; }
    public double getRating() { return rating; }
    public String getPlot() { return plot; }
    public String getPosterPath() { return posterPath; }
    public int getReleaseYear() { return releaseYear; }
    public List<String> getGenres() { return genres; }

    public Image getPosterImage() {
        try {
            // Use the full correct path
            String imagePath = "/org/example/movieappbrowser/images/" + posterPath;
            InputStream stream = getClass().getResourceAsStream(imagePath);

            if (stream != null) {
                return new Image(stream);
            }

            // Fallback to default poster with correct path
            InputStream defaultStream = getClass().getResourceAsStream(
                    "/org/example/movieappbrowser/images/default_poster.jpg");

            if (defaultStream != null) {
                return new Image(defaultStream);
            }

            return createColorPlaceholder();
        } catch (Exception e) {
            e.printStackTrace();
            return createColorPlaceholder();
        }
    }

    private Image createColorPlaceholder() {
        // Creates a simple colored rectangle as last resort
        WritableImage img = new WritableImage(200, 300);
        PixelWriter pw = img.getPixelWriter();
        for (int y = 0; y < 300; y++) {
            for (int x = 0; x < 200; x++) {
                pw.setColor(x, y, Color.LIGHTGRAY);
            }
        }
        return img;
    }
}