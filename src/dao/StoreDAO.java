package dao;

import ds.SinglyLinkedList;
import model.Store;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class StoreDAO {

    public SinglyLinkedList<Store> findAll() throws SQLException {
        SinglyLinkedList<Store> list = new SinglyLinkedList<>();
        String sql = "SELECT * FROM store ORDER BY store_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.addLast(new Store(
                        rs.getInt("store_id"),
                        rs.getString("name"),
                        rs.getString("city"),
                        rs.getString("phone")));
            }
        }
        return list;
    }

    /** Inserts the store and returns the auto-generated store_id. */
    public int insert(Store s) throws SQLException {
        String sql = "INSERT INTO store (name, city, phone) VALUES (?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getCity());
            ps.setString(3, s.getPhone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public boolean delete(int storeId) throws SQLException {
        String sql = "DELETE FROM store WHERE store_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, storeId);
            return ps.executeUpdate() > 0;
        }
    }
}
