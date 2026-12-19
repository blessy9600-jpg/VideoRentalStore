package service;

import dao.MovieDAO;
import ds.SinglyLinkedList;
import model.Movie;

import java.sql.SQLException;

/** Movie module: keeps a linked list in memory and mirrors every change to MySQL. */
public class MovieService {

    private final MovieDAO dao = new MovieDAO();
    private final SinglyLinkedList<Movie> movies;

    public MovieService() throws SQLException {
        this.movies = dao.findAll();   // load DB rows into the linked list
    }

    public Movie addMovie(int storeId, String title, String genre, int year, double rent, int copies) throws SQLException {
        return addMovie(storeId, title, genre, "English", year, rent, copies);
    }

    public Movie addMovie(int storeId, String title, String genre, String language, int year, double rent, int copies)
            throws SQLException {
        validate(title, rent, copies);
        Movie m = new Movie(0, storeId, title.trim(), genre, year, rent, copies, copies);
        m.setLanguage(language);
        m.setId(dao.insert(m));
        movies.addLast(m);
        return m;
    }

    /** Edits a movie. Changing the number of copies keeps the issued copies: available = available + difference. */
    public Movie updateMovie(int id, int storeId, String title, String genre, String language, int year,
                             double rent, int totalCopies) throws SQLException {
        validate(title, rent, totalCopies);
        Movie m = findById(id);
        if (m == null) throw new IllegalStateException("Movie " + id + " not found.");
        int issued = m.getTotalCopies() - m.getAvailableCopies();
        if (totalCopies < issued)
            throw new IllegalStateException("Total copies cannot be less than the " + issued + " copies currently rented out.");
        Movie edited = new Movie(id, storeId, title.trim(), genre, year, rent, totalCopies, totalCopies - issued);
        edited.setLanguage(language);
        if (!dao.update(edited)) throw new IllegalStateException("The movie could not be updated.");
        m.setStoreId(storeId);
        m.setTitle(title.trim());
        m.setGenre(genre);
        m.setLanguage(language);
        m.setYear(year);
        m.setRentPerDay(rent);
        m.setTotalCopies(totalCopies);
        m.setAvailableCopies(totalCopies - issued);
        return m;
    }

    private static void validate(String title, double rent, int copies) {
        if (title == null || title.trim().isEmpty()) throw new IllegalStateException("Enter the movie title.");
        if (rent < 0) throw new IllegalStateException("Enter a valid rent per day.");
        if (copies < 1) throw new IllegalStateException("A movie needs at least one copy.");
    }

    public boolean deleteMovie(int id) throws SQLException {
        if (!dao.delete(id)) {
            return false;
        }
        return movies.removeFirst(m -> m.getId() == id);
    }

    public Movie findById(int id) {
        return movies.find(m -> m.getId() == id);
    }

    /** Case-insensitive partial title match, traversing the linked list. */
    public SinglyLinkedList<Movie> searchByTitle(String keyword) {
        String k = keyword.toLowerCase();
        return movies.filter(m -> m.getTitle().toLowerCase().contains(k));
    }

    public SinglyLinkedList<Movie> searchByGenre(String genre) {
        return movies.filter(m -> m.getGenre() != null && m.getGenre().equalsIgnoreCase(genre));
    }

    public SinglyLinkedList<Movie> getAvailableMovies() {
        return movies.filter(m -> m.getAvailableCopies() > 0);
    }

    public SinglyLinkedList<Movie> getAll() {
        return movies;
    }
}
