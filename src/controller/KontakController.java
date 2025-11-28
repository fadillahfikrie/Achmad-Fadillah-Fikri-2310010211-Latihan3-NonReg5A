package controller;

import model.Kontak;
import model.KontakDAO;
import java.sql.SQLException;
import java.util.List;

public class KontakController {
    private KontakDAO contactDAO;

    public KontakController() {
        contactDAO = new KontakDAO();
    }

    public List<Kontak> getAllContacts() throws SQLException {
        return contactDAO.getAllContacts();
    }

    public void addContact(String nama, String nomorTelepon, String kategori) throws SQLException {
        contactDAO.addContact(new Kontak(0, nama, nomorTelepon, kategori));
    }

    public void updateContact(int id, String nama, String nomorTelepon, String kategori) throws SQLException {
        contactDAO.updateContact(new Kontak(id, nama, nomorTelepon, kategori));
    }

    public void deleteContact(int id) throws SQLException {
        contactDAO.deleteContact(id);
    }

    public List<Kontak> searchContacts(String keyword) throws SQLException {
        return contactDAO.searchContacts(keyword);
    }

    public boolean isDuplicatePhoneNumber(String nomorTelepon, Integer excludeId) throws SQLException {
        return contactDAO.isDuplicatePhoneNumber(nomorTelepon, excludeId);
    }
}
