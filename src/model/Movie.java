package model;

public class Movie {
    private int id;
    private int storeId;
    private String title;
    private String genre;
    private int year;
    private double rentPerDay;
    private int totalCopies;
    private int availableCopies;
    private String language = "English";

    public Movie(int id, int storeId, String title, String genre, int year,
                 double rentPerDay, int totalCopies, int availableCopies) {
        this.id = id;
        this.storeId = storeId;
        this.title = title;
        this.genre = genre;
        this.year = year;
        this.rentPerDay = rentPerDay;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language == null || language.trim().isEmpty() ? "English" : language.trim(); }
    public void setStoreId(int storeId) { this.storeId = storeId; }
    public void setTitle(String title) { this.title = title; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setYear(int year) { this.year = year; }
    public void setRentPerDay(double rentPerDay) { this.rentPerDay = rentPerDay; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getStoreId() { return storeId; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getYear() { return year; }
    public double getRentPerDay() { return rentPerDay; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    @Override
    public String toString() {
        return String.format("%-4d store=%-3d %-25s %-10s %-6d %8.2f %6d/%d",
                id, storeId, title, genre, year, rentPerDay, availableCopies, totalCopies);
    }
}
