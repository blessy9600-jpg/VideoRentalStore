package model;

import java.time.LocalDate;

public class Member {
    private int id;
    private String name;
    private String phone;
    private String email;
    private LocalDate joinDate;

    public Member(int id, String name, String phone, String email, LocalDate joinDate) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.joinDate = joinDate;
    }

    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public LocalDate getJoinDate() { return joinDate; }

    @Override
    public String toString() {
        return String.format("%-4d %-20s %-12s %-25s %s", id, name, phone, email, joinDate);
    }
}
