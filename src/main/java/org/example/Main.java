package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;import java.nio.file.Files;


public class Main {
    public static void main(String[] args) {
        String url = "jdbc:sqlite:filming_locations.db";
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found.");
            return;
        }

        String sql = "CREATE TABLE IF NOT EXISTS locations (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user TEXT NOT NULL," +
                "latitude REAL NOT NULL," +
                "longitude REAL NOT NULL," +
                "image BLOB" +
                ");";
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Database and table created.");

            byte[] imageBytes = Files.readAllBytes(Paths.get("C:\\Projects\\BackEnd\\FilmingLocations\\media\\wp2076707.jpg"));
            String insertSql = "INSERT INTO locations(user, latitude, longitude, image) VALUES (?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setString(1, "jonr68");
                pstmt.setDouble(2, 51.5074);
                pstmt.setDouble(3, -0.1278);
                pstmt.setBytes(4, imageBytes);
                pstmt.executeUpdate();
                System.out.println("Location saved.");
            }

            // Call the retrieval method
            retrieveAndSaveImage(conn, 2, "C:\\Projects\\BackEnd\\FilmingLocations\\media\\SavedImages\\testImage.jpg");
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }

    public static void retrieveAndSaveImage(Connection conn, int locationId, String outputPath) {
        String selectSql = "SELECT image FROM locations WHERE id = ?";
        try (PreparedStatement selectPstmt = conn.prepareStatement(selectSql)) {
            selectPstmt.setInt(1, locationId);
            ResultSet rs = selectPstmt.executeQuery();
            if (rs.next()) {
                byte[] dbImageBytes = rs.getBytes("image");
                if (dbImageBytes != null) {
                    Files.write(Paths.get(outputPath), dbImageBytes);
                    System.out.println("Image saved to folder.");
                } else {
                    System.out.println("No image found for this location.");
                }
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }
}
