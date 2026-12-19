package dao;

import ds.SinglyLinkedList;
import model.Movie;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class MovieDAO {

    public SinglyLinkedList<Movie> findAll() throws SQLException {
        SinglyLinkedList<Movie> list = new SinglyLinkedList<>();
        String sql = "SELECT * FROM movie ORDER BY movie_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Movie mv = new Movie(
                        rs.getInt("movie_id"),
                        rs.getInt("store_id"),
                        rs.getString("title"),
                        rs.getString("genre"),
                        rs.getInt("release_year"),
                        rs.getDouble("rent_per_day"),
                        rs.getInt("total_copies"),
                        rs.getInt("available_copies"));
                mv.setLanguage(rs.getString("language"));
                list.addLast(mv);
            }
        }
        return list;
    }

    /** Inserts the movie and returns the auto-generated movie_id. */
    public int insert(Movie m) throws SQLException {
        String sql = "INSERT INTO movie (store_id, title, genre, language, release_year, rent_per_day, total_copies, available_copies) "
                + "VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getStoreId());
            ps.setString(2, m.getTitle());
            ps.setString(3, m.getGenre());
            ps.setString(4, m.getLanguage());
            ps.setInt(5, m.getYear());
            ps.setDouble(6, m.getRentPerDay());
            ps.setInt(7, m.getTotalCopies());
            ps.setInt(8, m.getAvailableCopies());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public boolean delete(int movieId) throws SQLException {
        String sql = "DELETE FROM movie WHERE movie_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, movieId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Movie m) throws SQLException {
        String sql = "UPDATE movie SET store_id = ?, title = ?, genre = ?, language = ?, release_year = ?, "
                + "rent_per_day = ?, total_copies = ?, available_copies = ? WHERE movie_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, m.getStoreId());
            ps.setString(2, m.getTitle());
            ps.setString(3, m.getGenre());
            ps.setString(4, m.getLanguage());
            ps.setInt(5, m.getYear());
            ps.setDouble(6, m.getRentPerDay());
            ps.setInt(7, m.getTotalCopies());
            ps.setInt(8, m.getAvailableCopies());
            ps.setInt(9, m.getId());
            return ps.executeUpdate() > 0;
        }
    }
}
