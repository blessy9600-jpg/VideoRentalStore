package dao;

import ds.SinglyLinkedList;
import model.Fine;
import model.Rental;
import util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

public class RentalDAO {

    public SinglyLinkedList<Rental> findAll() throws SQLException {
        SinglyLinkedList<Rental> list = new SinglyLinkedList<>();
        String sql = "SELECT * FROM rental ORDER BY rental_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Date ret = rs.getDate("return_date");
                list.addLast(new Rental(
                        rs.getInt("rental_id"),
                        rs.getInt("movie_id"),
                        rs.getInt("member_id"),
                        rs.getDate("rent_date").toLocalDate(),
                        rs.getDate("due_date").toLocalDate(),
                        ret == null ? null : ret.toLocalDate(),
                        rs.getDouble("rent_amount"),
                        rs.getString("status")));
            }
        }
        return list;
    }

    /**
     * Issues a movie: inserts the rental row AND reduces available copies
     * inside ONE transaction, so the two tables can never get out of sync.
     * Returns the generated rental_id, or -1 if no copy was available.
     */
    public int issueRental(Rental r) throws SQLException {
        String reduceCopy = "UPDATE movie SET available_copies = available_copies - 1 "
                + "WHERE movie_id = ? AND available_copies > 0";
        String insertRental = "INSERT INTO rental (movie_id, member_id, rent_date, due_date, rent_amount, status) "
                + "VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement psCopy = con.prepareStatement(reduceCopy);
                 PreparedStatement psIns = con.prepareStatement(insertRental, Statement.RETURN_GENERATED_KEYS)) {

                psCopy.setInt(1, r.getMovieId());
                if (psCopy.executeUpdate() == 0) {
                    con.rollback();
                    return -1;
                }

                psIns.setInt(1, r.getMovieId());
                psIns.setInt(2, r.getMemberId());
                psIns.setDate(3, Date.valueOf(r.getRentDate()));
                psIns.setDate(4, Date.valueOf(r.getDueDate()));
                psIns.setDouble(5, r.getRentAmount());
                psIns.setString(6, Rental.ISSUED);
                psIns.executeUpdate();

                int newId;
                try (ResultSet keys = psIns.getGeneratedKeys()) {
                    newId = keys.next() ? keys.getInt(1) : -1;
                }
                con.commit();
                return newId;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Extends a rental: new due date and the larger rent amount. */
    public void renew(int rentalId, LocalDate newDue, double newAmount) throws SQLException {
        String sql = "UPDATE rental SET due_date = ?, rent_amount = ? WHERE rental_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(newDue));
            ps.setDouble(2, newAmount);
            ps.setInt(3, rentalId);
            ps.executeUpdate();
        }
    }

    /**
     * Returns a movie: marks the rental RETURNED, adds the copy back and
     * (if the return is late) inserts the fine - all in ONE transaction.
     * 'fine' may be null when the movie is returned on time.
     */
    public void returnRental(Rental r, LocalDate returnDate, Fine fine) throws SQLException {
        String updRental = "UPDATE rental SET return_date = ?, status = ? WHERE rental_id = ?";
        String addCopy = "UPDATE movie SET available_copies = available_copies + 1 WHERE movie_id = ?";
        String insFine = "INSERT INTO fine (rental_id, member_id, days_late, amount, paid, fine_date) "
                + "VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement psRental = con.prepareStatement(updRental);
                 PreparedStatement psCopy = con.prepareStatement(addCopy);
                 PreparedStatement psFine = con.prepareStatement(insFine, Statement.RETURN_GENERATED_KEYS)) {

                psRental.setDate(1, Date.valueOf(returnDate));
                psRental.setString(2, Rental.RETURNED);
                psRental.setInt(3, r.getId());
                psRental.executeUpdate();

                psCopy.setInt(1, r.getMovieId());
                psCopy.executeUpdate();

                if (fine != null) {
                    psFine.setInt(1, fine.getRentalId());
                    psFine.setInt(2, fine.getMemberId());
                    psFine.setInt(3, fine.getDaysLate());
                    psFine.setDouble(4, fine.getAmount());
                    psFine.setBoolean(5, false);
                    psFine.setDate(6, Date.valueOf(fine.getFineDate()));
                    psFine.executeUpdate();
                    try (ResultSet keys = psFine.getGeneratedKeys()) {
                        if (keys.next()) {
                            fine.setId(keys.getInt(1));
                        }
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
