package siakad.viewmodel;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siakad.dao.FakultasDAO;
import siakad.model.Fakultas;
import siakad.util.BaseViewModel;
import siakad.util.DialogUtil;
import siakad.util.Validator;

/**
 * Logika layar Fakultas: memuat daftar, validasi, simpan, ubah, hapus.
 */
public class FakultasViewModel extends BaseViewModel {

    private final FakultasDAO dao = new FakultasDAO();
    private List<Fakultas> items = new ArrayList<>();

    public List<Fakultas> getItems() {
        return items;
    }

    /** Memuat semua fakultas lalu memberi tahu View. */
    public void load() {
        try {
            items = dao.findAll();
            firePropertyChange("items", null, items);
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
        }
    }

    public boolean save(String nama) {
        try {
            Validator.requireNotBlank("Nama fakultas", nama);
            Validator.requireMaxLength("Nama fakultas", nama, 100);

            dao.insert(new Fakultas(nama.trim()));
            setMessage("Data berhasil disimpan.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return false;
        }
    }

    public boolean update(String fakultasId, String nama) {
        try {
            int id = Validator.parseInt("ID fakultas", fakultasId);
            Validator.requireNotBlank("Nama fakultas", nama);
            Validator.requireMaxLength("Nama fakultas", nama, 100);

            int baris = dao.update(new Fakultas(id, nama.trim()));
            if (baris == 0) {
                setMessage("Data tidak ditemukan.", true);
                return false;
            }
            setMessage("Data berhasil diubah.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e, ""), true);
            return false;
        }
    }

    public boolean delete(String fakultasId) {
        try {
            int id = Validator.parseInt("ID fakultas", fakultasId);

            int baris = dao.delete(id);
            if (baris == 0) {
                setMessage("Data tidak ditemukan.", true);
                return false;
            }
            setMessage("Data berhasil dihapus.", false);
            load();
            return true;
        } catch (IllegalArgumentException e) {
            setMessage(e.getMessage(), true);
            return false;
        } catch (SQLException e) {
            setMessage(DialogUtil.translateSql(e,
                    "Fakultas masih punya program studi, hapus prodi-nya dulu."), true);
            return false;
        }
    }
}
