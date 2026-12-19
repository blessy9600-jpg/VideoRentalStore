package model;

import java.time.LocalDate;

public class Fine {
    private int id;
    private int rentalId;
    private int memberId;
    private int daysLate;
    private double amount;
    private boolean paid;
    private LocalDate fineDate;

    public Fine(int id, int rentalId, int memberId, int daysLate,
                double amount, boolean paid, LocalDate fineDate) {
        this.id = id;
        this.rentalId = rentalId;
        this.memberId = memberId;
        this.daysLate = daysLate;
        this.amount = amount;
        this.paid = paid;
        this.fineDate = fineDate;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getRentalId() { return rentalId; }
    public int getMemberId() { return memberId; }
    public int getDaysLate() { return daysLate; }
    public double getAmount() { return amount; }
    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }
    public LocalDate getFineDate() { return fineDate; }

    @Override
    public String toString() {
        return String.format("%-4d rental=%-4d member=%-4d late=%-3d days  Rs.%-8.2f %-6s %s",
                id, rentalId, memberId, daysLate, amount, paid ? "PAID" : "UNPAID", fineDate);
    }
}
