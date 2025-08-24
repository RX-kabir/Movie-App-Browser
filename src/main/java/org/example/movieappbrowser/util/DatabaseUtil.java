package org.example.movieappbrowser.util;

import org.example.movieappbrowser.model.Movie;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseUtil {
    private static final String URL = "jdbc:oracle:thin:@localhost:1521:XE";
    private static final String USER = "r220041160";
    private static final String PASS = "adnan";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Oracle JDBC Driver not found", e);
        }
    }

    // Existing movie methods
    public static List<Movie> getAllMovies() throws SQLException {
        List<Movie> movies = new ArrayList<>();
        String query = "SELECT m.movie_id, m.title, m.cast, m.duration, " +
                "m.rating, m.plot, m.poster_path, m.release_year, " +
                "LISTAGG(g.name, ', ') WITHIN GROUP (ORDER BY g.name) AS genres " +
                "FROM movies m " +
                "LEFT JOIN movie_genres mg ON m.movie_id = mg.movie_id " +
                "LEFT JOIN genres g ON mg.genre_id = g.genre_id " +
                "GROUP BY m.movie_id, m.title, m.cast, m.duration, " +
                "m.rating, m.plot, m.poster_path, m.release_year";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                movies.add(new Movie(
                        rs.getInt("movie_id"),
                        rs.getString("title"),
                        Arrays.asList(rs.getString("cast").split(",\\s*")),
                        rs.getString("duration"),
                        rs.getDouble("rating"),
                        rs.getString("plot"),
                        rs.getString("poster_path"),
                        rs.getInt("release_year"),
                        Arrays.asList(rs.getString("genres").split(",\\s*"))
                ));
            }
        }
        return movies;
    }

    // Watch Later methods
    public static boolean addToWatchLater(int movieId) throws SQLException {
        String query = "INSERT INTO watch_later (user_id, movie_id, ADDED_DATE) VALUES (1, ?, SYSDATE)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, movieId);
            return stmt.executeUpdate() > 0;
        }
    }

    public static boolean removeFromWatchLater(int movieId) throws SQLException {
        String query = "DELETE FROM watch_later WHERE user_id = 1 AND movie_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, movieId);
            return stmt.executeUpdate() > 0;
        }
    }

    public static boolean isInWatchLater(int movieId) throws SQLException {
        String query = "SELECT 1 FROM watch_later WHERE user_id = 1 AND movie_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, movieId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static List<Movie> getWatchLaterMovies() throws SQLException {
        List<Movie> movies = new ArrayList<>();
        String query = """
            SELECT m.*, 
                   LISTAGG(g.name, ', ') WITHIN GROUP (ORDER BY g.name) AS genres
            FROM movies m
            JOIN watch_later w ON m.movie_id = w.movie_id
            LEFT JOIN movie_genres mg ON m.movie_id = mg.movie_id
            LEFT JOIN genres g ON mg.genre_id = g.genre_id
            WHERE w.user_id = 1
            GROUP BY m.movie_id, m.title, m.cast, m.duration, 
                     m.rating, m.plot, m.poster_path, m.release_year""";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                movies.add(new Movie(
                        rs.getInt("movie_id"),
                        rs.getString("title"),
                        Arrays.asList(rs.getString("cast").split(",\\s*")),
                        rs.getString("duration"),
                        rs.getDouble("rating"),
                        rs.getString("plot"),
                        rs.getString("poster_path"),
                        rs.getInt("release_year"),
                        Arrays.asList(rs.getString("genres").split(",\\s*"))
                ));
            }
        }
        return movies;
    }

    // Rating methods
    public static boolean submitRating(int movieId, int userId, double rating, String review) throws SQLException {
        String query = """
            MERGE INTO movie_ratings r
            USING (SELECT ? AS movie_id, ? AS user_id FROM dual) input
            ON (r.movie_id = input.movie_id AND r.user_id = input.user_id)
            WHEN MATCHED THEN
                UPDATE SET rating = ?, review = ?, review_date = SYSDATE
            WHEN NOT MATCHED THEN
                INSERT (movie_id, user_id, rating, review, review_date)
                VALUES (?, ?, ?, ?, SYSDATE)""";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, movieId);
            stmt.setInt(2, userId);
            stmt.setDouble(3, rating);
            stmt.setString(4, review);
            stmt.setInt(5, movieId);
            stmt.setInt(6, userId);
            stmt.setDouble(7, rating);
            stmt.setString(8, review);
            return stmt.executeUpdate() > 0;
        }
    }

    public static List<Map<String, Object>> getMovieRatings(int movieId) throws SQLException {
        List<Map<String, Object>> ratings = new ArrayList<>();
        String query = """
            SELECT r.rating, r.review, 
                   'User ' || r.user_id AS username, 
                   r.review_date
            FROM movie_ratings r
            WHERE r.movie_id = ?
            ORDER BY r.review_date DESC""";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, movieId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> rating = new HashMap<>();
                rating.put("rating", rs.getDouble("rating"));
                rating.put("review", rs.getString("review"));
                rating.put("username", rs.getString("username"));
                rating.put("date", rs.getDate("review_date"));
                ratings.add(rating);
            }
        }
        return ratings;
    }

    public static Double getUserRating(int movieId, int userId) throws SQLException {
        String query = "SELECT rating FROM movie_ratings WHERE movie_id = ? AND user_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, movieId);
            stmt.setInt(2, userId);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? rs.getDouble(1) : null;
        }
    }
}