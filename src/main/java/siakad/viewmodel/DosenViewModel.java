package siakad.viewmodel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.DosenDAO;
import siakad.model.Dosen;
import siakad.util.DialogUtil;

public class DosenViewModel extends BaseViewModel {

    private final DosenDAO dao = new DosenDAO();
    private List<Dosen> items = new ArrayList<>();

    public List<Dosen> getItems() { return items; }

    public void load() {
        try {
            items = dao.findAll();
            firePropertyChange("items", null, items);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    private Dosen build(String kodeDosen, String nama, String tipe) {
        String kode = kodeDosen == null ? "" : kodeDosen.trim().toUpperCase();
        if (kode.isEmpty() || kode.length() > 10) {
            throw new IllegalArgumentException("Kode dosen wajib diisi (maksimal 10 karakter).");
        }
        String n = nama == null ? "" : nama.trim();
        if (n.isEmpty()) throw new IllegalArgumentException("Nama dosen wajib diisi.");
        if (n.length() > 100) throw new IllegalArgumentException("Nama dosen maksimal 100 karakter.");
        if (!"dosen".equals(tipe) && !"asisten".equals(tipe)) {
            throw new IllegalArgumentException("Tipe harus dosen atau asisten.");
        }
        return new Dosen(kode, n, tipe);
    }

    public boolean save(String kodeDosen, String nama, String tipe) {
        try {
            dao.insert(build(kodeDosen, nama, tipe));
            setMessage("Data berhasil disimpan.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, "Kode dosen sudah terdaftar."), true);
        }
        return false;
    }

    public boolean update(String kodeDosen, String nama, String tipe) {
        try {
            int n = dao.update(build(kodeDosen, nama, tipe));
            if (n == 0) { setMessage("Data tidak ditemukan.", true); return false; }
            setMessage("Data berhasil diubah.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
        return false;
    }

    public boolean delete(String kodeDosen) {
        try {
            int n = dao.delete(kodeDosen == null ? "" : kodeDosen.trim().toUpperCase());
            if (n == 0) { setMessage("Data tidak ditemukan.", true); return false; }
            setMessage("Data berhasil dihapus.", false);
            load();
            return true;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, "Dosen masih mengajar kelas, menjadi dosen wali, atau punya akun."), true);
        }
        return false;
    }

    private void firePropertyChange(String items, Object object, List<Dosen> items0) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    private void setMessage(String translateSql, boolean b) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
