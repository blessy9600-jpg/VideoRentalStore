package ui;

import dao.AdminDAO;
import service.FineService;
import service.MemberService;
import service.MovieService;
import service.RentalService;
import service.StoreService;
import util.Clock;

import java.sql.SQLException;

/** Holds the services (each one keeps its own linked list in memory) shared by every page. */
public final class App {

    public static final AdminDAO admin = new AdminDAO();
    public static StoreService stores;
    public static MovieService movies;
    public static MemberService members;
    public static FineService fines;
    public static RentalService rentals;
    public static MainFrame frame;

    private App() {
    }

    /** (Re)loads every linked list from MySQL. Creates sample data the first time. */
    public static void load() throws SQLException {
        admin.ensureSchema();
        admin.seedIfEmpty();
        Clock.setOffset(admin.loadClockOffset());
        stores = new StoreService();
        movies = new MovieService();
        members = new MemberService();
        fines = new FineService();
        rentals = new RentalService(movies, members, fines);
    }

    public static String movieTitle(int id) {
        model.Movie m = movies.findById(id);
        return m == null ? "Movie #" + id : m.getTitle();
    }

    public static String memberName(int id) {
        model.Member m = members.findById(id);
        return m == null ? "Member #" + id : m.getName();
    }

    public static String money(double v) {
        return String.format("Rs. %,.2f", v);
    }
}
