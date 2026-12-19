package dao;

import ds.SinglyLinkedList;
import model.Fine;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FineDAO {

    public SinglyLinkedList<Fine> findAll() throws SQLException {
        SinglyLinkedList<Fine> list = new SinglyLinkedList<>();
        String sql = "SELECT * FROM fine ORDER BY fine_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.addLast(new Fine(
                        rs.getInt("fine_id"),
                        rs.getInt("rental_id"),
                        rs.getInt("member_id"),
                        rs.getInt("days_late"),
                        rs.getDouble("amount"),
                        rs.getBoolean("paid"),
                        rs.getDate("fine_date").toLocalDate()));
            }
        }
        return list;
    }

    public boolean markPaid(int fineId) throws SQLException {
        String sql = "UPDATE fine SET paid = TRUE WHERE fine_id = ? AND paid = FALSE";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, fineId);
            return ps.executeUpdate() > 0;
        }
    }
}
