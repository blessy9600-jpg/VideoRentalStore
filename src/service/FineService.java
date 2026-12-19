package service;

import dao.FineDAO;
import ds.SinglyLinkedList;
import model.Fine;

import java.sql.SQLException;

/** Fine module. Fines are CREATED by RentalService when a late movie is returned. */
public class FineService {

    /** Fine charged for every day a movie is returned after its due date. */
    public static final double FINE_PER_DAY = 10.0;

    private final FineDAO dao = new FineDAO();
    private final SinglyLinkedList<Fine> fines;

    public FineService() throws SQLException {
        this.fines = dao.findAll();
    }

    /** Called by RentalService after the fine row has been saved in MySQL. */
    void addToMemory(Fine fine) {
        fines.addLast(fine);
    }

    public boolean payFine(int fineId) throws SQLException {
        Fine f = fines.find(x -> x.getId() == fineId);
        if (f == null || f.isPaid()) {
            return false;
        }
        if (dao.markPaid(fineId)) {
            f.setPaid(true);
            return true;
        }
        return false;
    }

    public boolean hasUnpaidFines(int memberId) {
        return fines.find(f -> f.getMemberId() == memberId && !f.isPaid()) != null;
    }

    public double totalUnpaid(int memberId) {
        double total = 0;
        for (Fine f : fines) {
            if (f.getMemberId() == memberId && !f.isPaid()) {
                total += f.getAmount();
            }
        }
        return total;
    }

    public SinglyLinkedList<Fine> getUnpaid() {
        return fines.filter(f -> !f.isPaid());
    }

    public SinglyLinkedList<Fine> getByMember(int memberId) {
        return fines.filter(f -> f.getMemberId() == memberId);
    }

    public SinglyLinkedList<Fine> getAll() {
        return fines;
    }
}
