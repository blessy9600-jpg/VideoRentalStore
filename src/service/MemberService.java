package service;

import dao.MemberDAO;
import ds.SinglyLinkedList;
import model.Member;

import java.sql.SQLException;


/** Member module: linked list in memory + MySQL persistence. */
public class MemberService {

    private final MemberDAO dao = new MemberDAO();
    private final SinglyLinkedList<Member> members;

    public MemberService() throws SQLException {
        this.members = dao.findAll();
    }

    public Member addMember(String name, String phone, String email) throws SQLException {
        if (name == null || name.trim().isEmpty()) throw new IllegalStateException("Enter the member's name.");
        if (phone != null && !phone.trim().isEmpty() && !phone.trim().matches("[0-9+\\-\\s]{7,15}"))
            throw new IllegalStateException("Enter a valid phone number.");
        Member m = new Member(0, name.trim(), phone, email, util.Clock.today());
        m.setId(dao.insert(m));
        members.addLast(m);
        return m;
    }

    public Member updateMember(int id, String name, String phone, String email) throws SQLException {
        if (name == null || name.trim().isEmpty()) throw new IllegalStateException("Enter the member's name.");
        if (phone != null && !phone.trim().isEmpty() && !phone.trim().matches("[0-9+\\-\\s]{7,15}"))
            throw new IllegalStateException("Enter a valid phone number.");
        Member m = findById(id);
        if (m == null) throw new IllegalStateException("Member " + id + " not found.");
        Member edited = new Member(id, name.trim(), phone, email, m.getJoinDate());
        if (!dao.update(edited)) throw new IllegalStateException("The member could not be updated.");
        m.setName(name.trim());
        m.setPhone(phone);
        m.setEmail(email);
        return m;
    }

    public boolean deleteMember(int id) throws SQLException {
        if (!dao.delete(id)) {
            return false;
        }
        return members.removeFirst(m -> m.getId() == id);
    }

    public Member findById(int id) {
        return members.find(m -> m.getId() == id);
    }

    public SinglyLinkedList<Member> searchByName(String keyword) {
        String k = keyword.toLowerCase();
        return members.filter(m -> m.getName().toLowerCase().contains(k));
    }

    public SinglyLinkedList<Member> getAll() {
        return members;
    }
}
