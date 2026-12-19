package service;

import dao.StoreDAO;
import ds.SinglyLinkedList;
import model.Store;

import java.sql.SQLException;

/** Store module: the shop's branches. Linked list in memory + MySQL persistence. */
public class StoreService {

    private final StoreDAO dao = new StoreDAO();
    private final SinglyLinkedList<Store> stores;

    public StoreService() throws SQLException {
        this.stores = dao.findAll();
    }

    public Store addStore(String name, String city, String phone) throws SQLException {
        if (name == null || name.trim().isEmpty()) throw new IllegalStateException("Enter the store name.");
        if (phone != null && !phone.trim().isEmpty() && !phone.trim().matches("[0-9+\\-\\s]{7,15}"))
            throw new IllegalStateException("Enter a valid phone number.");
        Store s = new Store(0, name.trim(), city == null ? "" : city.trim(), phone == null ? "" : phone.trim());
        s.setId(dao.insert(s));
        stores.addLast(s);
        return s;
    }

    public boolean deleteStore(int id) throws SQLException {
        if (!dao.delete(id)) {
            return false;
        }
        return stores.removeFirst(s -> s.getId() == id);
    }

    public Store findById(int id) {
        return stores.find(s -> s.getId() == id);
    }

    public SinglyLinkedList<Store> searchByName(String keyword) {
        String k = keyword.toLowerCase();
        return stores.filter(s -> s.getName().toLowerCase().contains(k) || s.getCity().toLowerCase().contains(k));
    }

    public SinglyLinkedList<Store> getAll() {
        return stores;
    }
}
