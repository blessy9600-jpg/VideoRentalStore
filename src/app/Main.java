package app;

import ds.SinglyLinkedList;
import model.Fine;
import model.Member;
import model.Movie;
import model.Store;
import model.Rental;
import service.FineService;
import service.MemberService;
import service.MovieService;
import service.StoreService;
import service.RentalService;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    private static final Scanner sc = new Scanner(System.in);

    private static StoreService storeService;
    private static MovieService movieService;
    private static MemberService memberService;
    private static FineService fineService;
    private static RentalService rentalService;

    public static void main(String[] args) {
        try {
            storeService = new StoreService();
            movieService = new MovieService();
            memberService = new MemberService();
            fineService = new FineService();
            rentalService = new RentalService(movieService, memberService, fineService);
        } catch (SQLException e) {
            System.out.println("Cannot connect to the database: " + e.getMessage());
            System.out.println("Check db.properties, that MySQL is running, and that sql/schema.sql was executed.");
            return;
        }

        while (true) {
            System.out.println("\n===== VIDEO RENTAL STORE =====");
            System.out.println("1. Movie Management");
            System.out.println("2. Member Management");
            System.out.println("3. Rental (Issue / Return)");
            System.out.println("4. Fine Management");
            System.out.println("5. Store Management");
            System.out.println("0. Exit");
            int choice = readInt("Choice: ");
            try {
                switch (choice) {
                    case 1: movieMenu(); break;
                    case 2: memberMenu(); break;
                    case 3: rentalMenu(); break;
                    case 4: fineMenu(); break;
                    case 5: storeMenu(); break;
                    case 0:
                        System.out.println("Goodbye!");
                        return;
                    default: System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ---------------------------------------------------------------- MOVIE
    private static void movieMenu() throws SQLException {
        while (true) {
            System.out.println("\n--- Movie Management ---");
            System.out.println("1. Add movie");
            System.out.println("2. View all movies");
            System.out.println("3. View available movies");
            System.out.println("4. Search by title");
            System.out.println("5. Search by genre");
            System.out.println("6. Delete movie");
            System.out.println("0. Back");
            switch (readInt("Choice: ")) {
                case 1:
                    printStores(storeService.getAll());
                    int storeId = readInt("Store ID that stocks this movie: ");
                    if (storeService.findById(storeId) == null) {
                        System.out.println("Store not found.");
                        break;
                    }
                    String title = readLine("Title: ");
                    String genre = readLine("Genre: ");
                    int year = readInt("Release year: ");
                    double rent = readDouble("Rent per day: ");
                    int copies = readInt("Number of copies: ");
                    Movie m = movieService.addMovie(storeId, title, genre, year, rent, copies);
                    System.out.println("Movie added with ID " + m.getId());
                    break;
                case 2: printMovies(movieService.getAll()); break;
                case 3: printMovies(movieService.getAvailableMovies()); break;
                case 4: printMovies(movieService.searchByTitle(readLine("Title keyword: "))); break;
                case 5: printMovies(movieService.searchByGenre(readLine("Genre: "))); break;
                case 6:
                    int id = readInt("Movie ID to delete: ");
                    try {
                        System.out.println(movieService.deleteMovie(id) ? "Movie deleted." : "Movie not found.");
                    } catch (SQLException e) {
                        System.out.println("Cannot delete (movie probably has rental history): " + e.getMessage());
                    }
                    break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    // ---------------------------------------------------------------- STORE
    private static void storeMenu() throws SQLException {
        while (true) {
            System.out.println("\n--- Store Management ---");
            System.out.println("1. Add store");
            System.out.println("2. View all stores");
            System.out.println("3. Search by name or city");
            System.out.println("4. View movies stocked at a store");
            System.out.println("5. Delete store");
            System.out.println("0. Back");
            switch (readInt("Choice: ")) {
                case 1:
                    String name = readLine("Store name: ");
                    String city = readLine("City: ");
                    String phone = readLine("Phone: ");
                    Store s = storeService.addStore(name, city, phone);
                    System.out.println("Store added with ID " + s.getId());
                    break;
                case 2: printStores(storeService.getAll()); break;
                case 3: printStores(storeService.searchByName(readLine("Keyword: "))); break;
                case 4:
                    int sid = readInt("Store ID: ");
                    printMovies(movieService.getAll().filter(mv -> mv.getStoreId() == sid));
                    break;
                case 5:
                    int id = readInt("Store ID to delete: ");
                    if (movieService.getAll().find(mv -> mv.getStoreId() == id) != null) {
                        System.out.println("This store still stocks movies. Delete them first.");
                        break;
                    }
                    System.out.println(storeService.deleteStore(id) ? "Store deleted." : "Store not found.");
                    break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    // --------------------------------------------------------------- MEMBER
    private static void memberMenu() throws SQLException {
        while (true) {
            System.out.println("\n--- Member Management ---");
            System.out.println("1. Add member");
            System.out.println("2. View all members");
            System.out.println("3. Search by name");
            System.out.println("4. Delete member");
            System.out.println("0. Back");
            switch (readInt("Choice: ")) {
                case 1:
                    String name = readLine("Name: ");
                    String phone = readLine("Phone: ");
                    String email = readLine("Email: ");
                    Member m = memberService.addMember(name, phone, email);
                    System.out.println("Member added with ID " + m.getId());
                    break;
                case 2: printMembers(memberService.getAll()); break;
                case 3: printMembers(memberService.searchByName(readLine("Name keyword: "))); break;
                case 4:
                    int id = readInt("Member ID to delete: ");
                    try {
                        System.out.println(memberService.deleteMember(id) ? "Member deleted." : "Member not found.");
                    } catch (SQLException e) {
                        System.out.println("Cannot delete (member probably has rental history): " + e.getMessage());
                    }
                    break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    // --------------------------------------------------------------- RENTAL
    private static void rentalMenu() throws SQLException {
        while (true) {
            System.out.println("\n--- Rental ---");
            System.out.println("1. Issue movie");
            System.out.println("2. Return movie");
            System.out.println("3. View active rentals");
            System.out.println("4. View overdue rentals");
            System.out.println("5. View rental history of a member");
            System.out.println("6. View all rentals");
            System.out.println("0. Back");
            switch (readInt("Choice: ")) {
                case 1:
                    int movieId = readInt("Movie ID: ");
                    int memberId = readInt("Member ID: ");
                    int days = readInt("Number of days: ");
                    Rental r = rentalService.issueMovie(movieId, memberId, days);
                    System.out.printf("Issued! Rental ID %d, due on %s, rent = Rs.%.2f%n",
                            r.getId(), r.getDueDate(), r.getRentAmount());
                    break;
                case 2:
                    int rentalId = readInt("Rental ID: ");
                    Fine f = rentalService.returnMovie(rentalId);
                    if (f == null) {
                        System.out.println("Returned on time. No fine.");
                    } else {
                        System.out.printf("Returned LATE by %d day(s). Fine = Rs.%.2f (Fine ID %d)%n",
                                f.getDaysLate(), f.getAmount(), f.getId());
                    }
                    break;
                case 3: printRentals(rentalService.getActiveRentals()); break;
                case 4: printRentals(rentalService.getOverdueRentals()); break;
                case 5: printRentals(rentalService.getByMember(readInt("Member ID: "))); break;
                case 6: printRentals(rentalService.getAll()); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    // ----------------------------------------------------------------- FINE
    private static void fineMenu() throws SQLException {
        while (true) {
            System.out.println("\n--- Fine Management --- (Rs." + FineService.FINE_PER_DAY + " per late day)");
            System.out.println("1. View unpaid fines");
            System.out.println("2. View all fines");
            System.out.println("3. View fines of a member");
            System.out.println("4. Pay fine");
            System.out.println("0. Back");
            switch (readInt("Choice: ")) {
                case 1: printFines(fineService.getUnpaid()); break;
                case 2: printFines(fineService.getAll()); break;
                case 3: printFines(fineService.getByMember(readInt("Member ID: "))); break;
                case 4:
                    int id = readInt("Fine ID: ");
                    System.out.println(fineService.payFine(id)
                            ? "Fine paid." : "Fine not found or already paid.");
                    break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    // ------------------------------------------------------------- PRINTING
    private static void printMovies(SinglyLinkedList<Movie> list) {
        if (list.isEmpty()) { System.out.println("(no records)"); return; }
        System.out.printf("%-4s %-25s %-10s %-6s %8s %s%n", "ID", "Title", "Genre", "Year", "Rent/day", "Avail/Total");
        for (Movie m : list) System.out.println(m);
    }

    private static void printStores(SinglyLinkedList<Store> list) {
        if (list.isEmpty()) { System.out.println("(no records)"); return; }
        System.out.printf("%-4s %-30s %-15s %s%n", "ID", "Name", "City", "Phone");
        for (Store s : list) System.out.println(s);
    }

    private static void printMembers(SinglyLinkedList<Member> list) {
        if (list.isEmpty()) { System.out.println("(no records)"); return; }
        System.out.printf("%-4s %-20s %-12s %-25s %s%n", "ID", "Name", "Phone", "Email", "Joined");
        for (Member m : list) System.out.println(m);
    }

    private static void printRentals(SinglyLinkedList<Rental> list) {
        if (list.isEmpty()) { System.out.println("(no records)"); return; }
        for (Rental r : list) System.out.println(r);
    }

    private static void printFines(SinglyLinkedList<Fine> list) {
        if (list.isEmpty()) { System.out.println("(no records)"); return; }
        for (Fine f : list) System.out.println(f);
    }

    // ---------------------------------------------------------- INPUT HELPERS
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}
