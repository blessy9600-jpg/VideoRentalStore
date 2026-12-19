package service;

import dao.RentalDAO;
import ds.SinglyLinkedList;
import model.Fine;
import model.Member;
import model.Movie;
import model.Rental;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Rental module: issue / return movies. Ties together Movie, Member and Fine modules. */
public class RentalService {

    public static final int MAX_ACTIVE_RENTALS = 3;

    private final RentalDAO dao = new RentalDAO();
    private final SinglyLinkedList<Rental> rentals;
    private final MovieService movieService;
    private final MemberService memberService;
    private final FineService fineService;

    public RentalService(MovieService movieService, MemberService memberService,
                         FineService fineService) throws SQLException {
        this.movieService = movieService;
        this.memberService = memberService;
        this.fineService = fineService;
        this.rentals = dao.findAll();
    }

    /** Issues a movie to a member. Throws IllegalStateException with a readable message on rule violations. */
    public Rental issueMovie(int movieId, int memberId, int days) throws SQLException {
        if (days <= 0) {
            throw new IllegalStateException("Number of days must be at least 1.");
        }
        Movie movie = movieService.findById(movieId);
        if (movie == null) {
            throw new IllegalStateException("Movie " + movieId + " not found.");
        }
        Member member = memberService.findById(memberId);
        if (member == null) {
            throw new IllegalStateException("Member " + memberId + " not found.");
        }
        if (movie.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No copies of '" + movie.getTitle() + "' are available.");
        }
        if (fineService.hasUnpaidFines(memberId)) {
            throw new IllegalStateException(String.format(
                    "Member has unpaid fines of Rs.%.2f. Clear them first.", fineService.totalUnpaid(memberId)));
        }
        if (activeRentalCount(memberId) >= MAX_ACTIVE_RENTALS) {
            throw new IllegalStateException("Member already has " + MAX_ACTIVE_RENTALS + " movies issued.");
        }

        LocalDate today = util.Clock.today();
        Rental r = new Rental(0, movieId, memberId, today, today.plusDays(days),
                null, movie.getRentPerDay() * days, Rental.ISSUED);

        int id = dao.issueRental(r);          // one DB transaction
        if (id == -1) {
            throw new IllegalStateException("No copies available (someone else just took the last one).");
        }
        r.setId(id);
        movie.setAvailableCopies(movie.getAvailableCopies() - 1);   // keep linked-list copy in sync
        rentals.addLast(r);
        return r;
    }

    /** Returns a movie. If late, a fine is created automatically. Returns the fine, or null if on time. */
    public Fine returnMovie(int rentalId) throws SQLException {
        Rental r = rentals.find(x -> x.getId() == rentalId && x.isIssued());
        if (r == null) {
            throw new IllegalStateException("No active rental with id " + rentalId + ".");
        }

        LocalDate today = util.Clock.today();
        long lateDays = ChronoUnit.DAYS.between(r.getDueDate(), today);
        Fine fine = null;
        if (lateDays > 0) {
            fine = new Fine(0, r.getId(), r.getMemberId(), (int) lateDays,
                    lateDays * FineService.FINE_PER_DAY, false, today);
        }

        dao.returnRental(r, today, fine);     // one DB transaction

        r.setReturnDate(today);
        r.setStatus(Rental.RETURNED);
        Movie movie = movieService.findById(r.getMovieId());
        if (movie != null) {
            movie.setAvailableCopies(movie.getAvailableCopies() + 1);
        }
        if (fine != null) {
            fineService.addToMemory(fine);
        }
        return fine;
    }

    public static final int MAX_RENEW_DAYS = 7;

    /** Extends an active rental that is not yet overdue by 1-7 more days; the extra rent is added. */
    public Rental renewRental(int rentalId, int extraDays) throws SQLException {
        Rental r = rentals.find(x -> x.getId() == rentalId && x.isIssued());
        if (r == null) {
            throw new IllegalStateException("No active rental with id " + rentalId + ".");
        }
        if (extraDays < 1 || extraDays > MAX_RENEW_DAYS) {
            throw new IllegalStateException("You can renew for 1 to " + MAX_RENEW_DAYS + " days.");
        }
        if (r.getDueDate().isBefore(util.Clock.today())) {
            throw new IllegalStateException("This rental is overdue. Return it first (a fine will be raised).");
        }
        Movie movie = movieService.findById(r.getMovieId());
        double extra = movie == null ? 0 : movie.getRentPerDay() * extraDays;
        LocalDate newDue = r.getDueDate().plusDays(extraDays);
        double newAmount = r.getRentAmount() + extra;
        dao.renew(r.getId(), newDue, newAmount);
        r.setDueDate(newDue);
        r.setRentAmount(newAmount);
        return r;
    }

    public Rental findById(int id) {
        return rentals.find(r -> r.getId() == id);
    }

    public int activeRentalCount(int memberId) {
        int count = 0;
        for (Rental r : rentals) {
            if (r.getMemberId() == memberId && r.isIssued()) {
                count++;
            }
        }
        return count;
    }

    public SinglyLinkedList<Rental> getActiveRentals() {
        return rentals.filter(Rental::isIssued);
    }

    public SinglyLinkedList<Rental> getOverdueRentals() {
        LocalDate today = util.Clock.today();
        return rentals.filter(r -> r.isIssued() && r.getDueDate().isBefore(today));
    }

    public SinglyLinkedList<Rental> getByMember(int memberId) {
        return rentals.filter(r -> r.getMemberId() == memberId);
    }

    public SinglyLinkedList<Rental> getAll() {
        return rentals;
    }
}
