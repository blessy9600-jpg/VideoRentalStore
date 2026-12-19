package model;

/** A branch of the rental shop. Every movie (and its copies) is stocked at one store. */
public class Store {
    private int id;
    private String name;
    private String city;
    private String phone;

    public Store(int id, String name, String city, String phone) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.phone = phone;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public String getPhone() { return phone; }

    @Override
    public String toString() {
        return String.format("%-4d %-30s %-15s %s", id, name, city, phone);
    }
}
