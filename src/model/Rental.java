package model;

import java.time.LocalDate;

public class Rental {
    public static final String ISSUED = "ISSUED";
    public static final String RETURNED = "RETURNED";

    private int id;
    private int movieId;
    private int memberId;
    private LocalDate rentDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double rentAmount;
    private String status;

    public Rental(int id, int movieId, int memberId, LocalDate rentDate, LocalDate dueDate,
                  LocalDate returnDate, double rentAmount, String status) {
        this.id = id;
        this.movieId = movieId;
        this.memberId = memberId;
        this.rentDate = rentDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.rentAmount = rentAmount;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getMovieId() { return movieId; }
    public int getMemberId() { return memberId; }
    public LocalDate getRentDate() { return rentDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public double getRentAmount() { return rentAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setRentAmount(double rentAmount) { this.rentAmount = rentAmount; }

    public boolean isIssued() {
        return ISSUED.equals(status);
    }

    @Override
    public String toString() {
        return String.format("%-4d movie=%-4d member=%-4d %s -> due %s  returned=%-10s %8.2f  %s",
                id, movieId, memberId, rentDate, dueDate,
                returnDate == null ? "-" : returnDate.toString(), rentAmount, status);
    }
}
