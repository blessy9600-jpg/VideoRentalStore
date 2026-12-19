package dao;

import ds.SinglyLinkedList;
import model.Member;
import util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class MemberDAO {

    public SinglyLinkedList<Member> findAll() throws SQLException {
        SinglyLinkedList<Member> list = new SinglyLinkedList<>();
        String sql = "SELECT * FROM member ORDER BY member_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.addLast(new Member(
                        rs.getInt("member_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getDate("join_date").toLocalDate()));
            }
        }
        return list;
    }

    /** Inserts the member and returns the auto-generated member_id. */
    public int insert(Member m) throws SQLException {
        String sql = "INSERT INTO member (name, phone, email, join_date) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getPhone());
            ps.setString(3, m.getEmail());
            ps.setDate(4, Date.valueOf(m.getJoinDate()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public boolean delete(int memberId) throws SQLException {
        String sql = "DELETE FROM member WHERE member_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, memberId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(Member m) throws SQLException {
        String sql = "UPDATE member SET name = ?, phone = ?, email = ? WHERE member_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getPhone());
            ps.setString(3, m.getEmail());
            ps.setInt(4, m.getId());
            return ps.executeUpdate() > 0;
        }
    }
}
