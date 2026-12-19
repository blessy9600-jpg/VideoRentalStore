package dao;

import util.Clock;
import util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;

/** Housekeeping JDBC: demo clock offset (app_setting table) and sample data seeding/reset. */
public class AdminDAO {

    /* ---------------------------------------------------------- clock offset */

    public int loadClockOffset() throws SQLException {
        String sql = "SELECT value FROM app_setting WHERE name = 'clock_offset'";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? Integer.parseInt(rs.getString(1)) : 0;
        }
    }

    public void saveClockOffset(int days) throws SQLException {
        String sql = "INSERT INTO app_setting (name, value) VALUES ('clock_offset', ?) "
                + "ON DUPLICATE KEY UPDATE value = VALUES(value)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(days));
            ps.executeUpdate();
        }
    }

    /* ------------------------------------------------------------- seeding */

    /** Adds the 'language' column when the database was created by an older schema.sql. */
    public void ensureSchema() throws SQLException {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM information_schema.COLUMNS "
                     + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'movie' AND COLUMN_NAME = 'language'")) {
            rs.next();
            if (rs.getInt(1) == 0) {
                try (Statement alter = con.createStatement()) {
                    alter.execute("ALTER TABLE movie ADD COLUMN language VARCHAR(30) NOT NULL DEFAULT 'English' AFTER genre");
                }
            }
        }
    }

    /** Fills an empty database with sample data. Returns true if it seeded. */
    public boolean seedIfEmpty() throws SQLException {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT (SELECT COUNT(*) FROM movie) + (SELECT COUNT(*) FROM member)")) {
            rs.next();
            if (rs.getInt(1) > 0) {
                return false;
            }
        }
        reset();
        return true;
    }

    /** Deletes every row and loads the sample data again (IDs restart at 1). */
    public void reset() throws SQLException {
        LocalDate t = LocalDate.now();
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                try (Statement st = con.createStatement()) {
                    st.execute("SET FOREIGN_KEY_CHECKS = 0");
                    st.execute("TRUNCATE TABLE fine");
                    st.execute("TRUNCATE TABLE rental");
                    st.execute("TRUNCATE TABLE movie");
                    st.execute("TRUNCATE TABLE store");
                    st.execute("TRUNCATE TABLE member");
                    st.execute("DELETE FROM app_setting WHERE name = 'clock_offset'");
                    st.execute("SET FOREIGN_KEY_CHECKS = 1");
                }

                String sto = "INSERT INTO store (name, city, phone) VALUES (?,?,?)";
                String[][] stores = {
                    {"Reel Counter - T Nagar", "Chennai", "044-24341122"},
                    {"Reel Counter - Anna Nagar", "Chennai", "044-26283344"},
                    {"Reel Counter - RS Puram", "Coimbatore", "0422-2551177"}
                };
                try (PreparedStatement ps = con.prepareStatement(sto)) {
                    for (String[] s : stores) {
                        ps.setString(1, s[0]);
                        ps.setString(2, s[1]);
                        ps.setString(3, s[2]);
                        ps.executeUpdate();
                    }
                }

                String mv = "INSERT INTO movie (store_id, title, genre, language, release_year, rent_per_day, total_copies, available_copies) VALUES (?,?,?,?,?,?,?,?)";
                Object[][] movies = {
                    {"Inception", "Sci-Fi", "English", 2010, 50.0, 3, 2, 1},
                    {"The Dark Knight", "Action", "English", 2008, 45.0, 2, 2, 1},
                    {"3 Idiots", "Comedy", "Hindi", 2009, 30.0, 4, 4, 1},
                    {"Interstellar", "Sci-Fi", "English", 2014, 55.0, 2, 1, 1},
                    {"Dangal", "Drama", "Hindi", 2016, 35.0, 3, 3, 2},
                    {"Drishyam", "Thriller", "Hindi", 2015, 30.0, 3, 3, 2},
                    {"Baahubali: The Beginning", "Action", "Telugu", 2015, 40.0, 2, 2, 2},
                    {"Zindagi Na Milegi Dobara", "Drama", "Hindi", 2011, 30.0, 2, 2, 3},
                    {"The Shawshank Redemption", "Drama", "English", 1994, 35.0, 2, 2, 3},
                    {"Vikram Vedha", "Thriller", "Tamil", 2017, 35.0, 2, 2, 3}
                };
                try (PreparedStatement ps = con.prepareStatement(mv)) {
                    for (Object[] m : movies) {
                        ps.setInt(1, (Integer) m[7]);
                        ps.setString(2, (String) m[0]);
                        ps.setString(3, (String) m[1]);
                        ps.setString(4, (String) m[2]);
                        ps.setInt(5, (Integer) m[3]);
                        ps.setDouble(6, (Double) m[4]);
                        ps.setInt(7, (Integer) m[5]);
                        ps.setInt(8, (Integer) m[6]);
                        ps.executeUpdate();
                    }
                }

                String mb = "INSERT INTO member (name, phone, email, join_date) VALUES (?,?,?,?)";
                Object[][] members = {
                    {"Arun Kumar", "9876543210", "arun.kumar@example.com", -120},
                    {"Priya Devi", "9123456780", "priya.devi@example.com", -75},
                    {"Karthik R", "9988776655", "karthik.r@example.com", -40},
                    {"Meena Subramanian", "9445566778", "meena.s@example.com", -12}
                };
                try (PreparedStatement ps = con.prepareStatement(mb)) {
                    for (Object[] m : members) {
                        ps.setString(1, (String) m[0]);
                        ps.setString(2, (String) m[1]);
                        ps.setString(3, (String) m[2]);
                        ps.setDate(4, Date.valueOf(t.plusDays((Integer) m[3])));
                        ps.executeUpdate();
                    }
                }

                // movie_id, member_id, rent offset, due offset, return offset (null = not returned), amount, status
                String rn = "INSERT INTO rental (movie_id, member_id, rent_date, due_date, return_date, rent_amount, status) VALUES (?,?,?,?,?,?,?)";
                Object[][] rentals = {
                    {3, 3, -12, -8, -5, 120.0, "RETURNED"},
                    {4, 1, -2, 1, null, 165.0, "ISSUED"},
                    {1, 2, -6, -2, null, 200.0, "ISSUED"},
                    {2, 4, -9, -6, -6, 135.0, "RETURNED"}
                };
                try (PreparedStatement ps = con.prepareStatement(rn)) {
                    for (Object[] r : rentals) {
                        ps.setInt(1, (Integer) r[0]);
                        ps.setInt(2, (Integer) r[1]);
                        ps.setDate(3, Date.valueOf(t.plusDays((Integer) r[2])));
                        ps.setDate(4, Date.valueOf(t.plusDays((Integer) r[3])));
                        if (r[4] == null) ps.setNull(5, Types.DATE);
                        else ps.setDate(5, Date.valueOf(t.plusDays((Integer) r[4])));
                        ps.setDouble(6, (Double) r[5]);
                        ps.setString(7, (String) r[6]);
                        ps.executeUpdate();
                    }
                }

                // Rental 1 (3 Idiots) came back 3 days late -> one unpaid fine
                String fn = "INSERT INTO fine (rental_id, member_id, days_late, amount, paid, fine_date) VALUES (?,?,?,?,?,?)";
                try (PreparedStatement ps = con.prepareStatement(fn)) {
                    ps.setInt(1, 1);
                    ps.setInt(2, 3);
                    ps.setInt(3, 3);
                    ps.setDouble(4, 30.0);
                    ps.setBoolean(5, false);
                    ps.setDate(6, Date.valueOf(t.plusDays(-5)));
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
        Clock.setOffset(0);
    }
}
